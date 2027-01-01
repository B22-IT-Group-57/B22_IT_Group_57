package lk.uom.qa.api.account;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

public final class AccountApi {

    private AccountApi() { }

    public static ApiResult register(APIRequestContext api, Object body) {
        return ApiClient.send(api, "POST", "/api/client/public/auth/register", null, body, null);
    }

    public static ApiResult logout(APIRequestContext api, String token) {
        return ApiClient.send(api, "POST", "/api/client/auth/logout", token, null, null);
    }

    public static ApiResult me(APIRequestContext api, String token) {
        return ApiClient.send(api, "GET", "/api/client/me", token, null, null);
    }
}
