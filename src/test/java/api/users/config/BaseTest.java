package api.users.config;

import api.users.db.DbHelper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.google.gson.Gson;
import io.restassured.RestAssured;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.containers.BindMode;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);
    private static final String IMAGE = "wiremock/wiremock:2.35.0";

    private static GenericContainer<?> dockerWiremock;

    private static WireMockServer localWiremock;

    protected static Gson gson;

    @BeforeSuite
    public void setUp() {
        Path mocks = Paths.get("mocks").toAbsolutePath().normalize();
        if (!Files.isDirectory(mocks.resolve("mappings"))) {
            throw new IllegalStateException("mocks/mappings folder did not found — " + mocks);
        }

        String baseUrl = startDocker(mocks);
        if (baseUrl == null) {
            baseUrl = startLocal(mocks);
        }

        RestAssured.baseURI = baseUrl;
        gson = new Gson();
        DbHelper.createTableIfNotExists();
    }

    private static String startDocker(Path mocks) {
        dockerWiremock = new GenericContainer<>(DockerImageName.parse(IMAGE))
                .withExposedPorts(8080)
                .withFileSystemBind(mocks.toString(), "/home/wiremock", BindMode.READ_WRITE)
                .waitingFor(Wait.forHttp("/__admin/mappings").forStatusCode(200));
        try {
            dockerWiremock.start();
            return "http://localhost:" + dockerWiremock.getMappedPort(8080);
        } catch (Throwable e) {
            try {
                if (dockerWiremock != null) {
                    dockerWiremock.stop();
                }
            } catch (Exception ignore) {
            }
            dockerWiremock = null;
            if (dockerMissing(e)) {
                log.warn("Docker is not available; using local WireMock.");
                return null;
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    private static String startLocal(Path mocks) {
        localWiremock = new WireMockServer(
                WireMockConfiguration.wireMockConfig()
                        .dynamicPort()
                        .usingFilesUnderDirectory(mocks.toString()));
        localWiremock.start();
        return "http://localhost:" + localWiremock.port();
    }

    private static boolean dockerMissing(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof IllegalStateException) {
                String msg = String.valueOf(t.getMessage());
                if (msg.contains("Could not find a valid Docker environment")) {
                    return true;
                }
            }
        }
        return false;
    }

    @AfterSuite(alwaysRun = true)
    public void tearDown() {
        if (dockerWiremock != null) {
            dockerWiremock.stop();
            dockerWiremock = null;
        }
        if (localWiremock != null && localWiremock.isRunning()) {
            localWiremock.stop();
            localWiremock = null;
        }
    }
}
