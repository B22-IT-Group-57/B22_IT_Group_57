package lk.uom.qa.api.users;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

/**
 * Client endpoints that my tests need to prepare a client account and to prove what
 * deactivation does to it. Registration is really Member 5's module (account), so these
 * methods are only used to set up data for the Users tests.
 */
public final class ClientAccountApi {

    private ClientAccountApi() { }

    public static ApiResult register(APIRequestContext api, Object body) {
        return ApiClient.send(api, "POST", "/api/client/public/auth/register", null, body, null);
    }

    /** Returns the result as it is, because some tests need to see a failed login. */
    public static ApiResult login(APIRequestContext api, String username, String password) {
        return ApiClient.send(api, "POST", "/api/client/public/auth/login", null,
                Map.of("username", username, "password", password), null);
    }

    public static ApiResult me(APIRequestContext api, String token) {
        return ApiClient.send(api, "GET", "/api/client/me", token, null, null);
    }
}
