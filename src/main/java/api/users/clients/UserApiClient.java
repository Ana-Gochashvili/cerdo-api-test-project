package api.users.clients;

import io.restassured.response.Response;

import java.util.Map;

public class UserApiClient extends BaseRequest {

    private static final String USERS = "/users";

    public Response getUsers() {
        return get(USERS);
    }

    public Response getUsersWithParams(Map<String, String> params) {
        return get(USERS, params);
    }
}
