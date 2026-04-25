package api.users.clients;

import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BaseRequest {

    protected Response get(String path) {
        return given()
                .when()
                .get(path)
                .then()
                .extract()
                .response();
    }

    protected Response get(String path, Map<String, String> queryParams) {
        return given()
                .queryParams(queryParams)
                .when()
                .get(path)
                .then()
                .extract()
                .response();
    }
}
