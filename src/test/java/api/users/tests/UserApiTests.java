package api.users.tests;

import api.users.clients.UserApiClient;
import api.users.config.BaseTest;
import api.users.dataproviders.UserDataProvider;
import api.users.db.DbHelper;
import api.users.models.User;
import api.users.utils.Utils;
import com.google.gson.reflect.TypeToken;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class UserApiTests extends BaseTest {

    private UserApiClient client;

    @BeforeClass
    public void initClient() {
        client = new UserApiClient();
    }

    @Test(dataProvider = "positiveData", dataProviderClass = UserDataProvider.class)
    public void positiveTest(Map<String, String> params, int expectedStatus, String testName) {
        Response response = params.isEmpty()
                ? client.getUsers()
                : client.getUsersWithParams(params);

        int actualStatus = response.statusCode();
        String result = actualStatus == expectedStatus ? "PASSED" : "FAILED";

        Assert.assertEquals(actualStatus, expectedStatus, testName + ": status");

        Type listType = new TypeToken<List<User>>() {}.getType();
        List<User> users = gson.fromJson(response.asString(), listType);

        Assert.assertNotNull(users, "Response should not be null");
        Assert.assertFalse(users.isEmpty(), "Should not be empty");

        List<String> filterProblems = Utils.filterErrors(users, params);
        Assert.assertTrue(filterProblems.isEmpty(),
                "Should not be empty");

        String sortProblem = Utils.sortError(users, params);
        if (sortProblem != null) {
            Assert.fail(testName + ": " + sortProblem);
        }

        DbHelper.saveResult(testName, result);
    }

    @Test(dataProvider = "negativeData", dataProviderClass = UserDataProvider.class)
    public void negativeTest(Map<String, String> params, int expectedStatus, String testName) {
        Response response = client.getUsersWithParams(params);

        int actualStatus = response.statusCode();
        String result = actualStatus == expectedStatus ? "PASSED" : "FAILED";

        Assert.assertEquals(actualStatus, expectedStatus,
                testName + ": expected " + expectedStatus + ", actual " + actualStatus);

        DbHelper.saveResult(testName, result);
    }
}
