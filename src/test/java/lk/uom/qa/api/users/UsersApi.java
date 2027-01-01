package lk.uom.qa.api.users;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

public final class UsersApi {

    private UsersApi() { }

    public static ApiResult search(APIRequestContext api, String token, String text) {
        return ApiClient.send(api, "GET", "/api/admin/users", token, null,
                Map.of("search", text));
    }

    public static ApiResult deactivate(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "PATCH", "/api/admin/users/" + id + "/deactivate", token, null, null);
    }
}