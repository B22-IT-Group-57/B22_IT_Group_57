package lk.uom.qa.api.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.microsoft.playwright.APIRequestContext;

import java.util.Map;

public final class AuthApi {

    private AuthApi() { }

    public static JsonNode adminLogin(APIRequestContext api, String user, String password) {
        return login(api, "/api/admin/auth/login", user, password);
    }

    public static JsonNode clientLogin(APIRequestContext api, String user, String password) {
        return login(api, "/api/client/public/auth/login", user, password);
    }

    private static JsonNode login(APIRequestContext api, String path, String user, String password) {
        ApiResult result = ApiClient.send(api, "POST", path, null,
                Map.of("username", user, "password", password), null);

        if (result.status() != 200) {
            throw new IllegalStateException(
                    "Login failed for " + user + ": " + result.status() + " " + result.body());
        }
        return result.data();
    }
}