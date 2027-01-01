package lk.uom.qa.api.users;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

/** Admin user management endpoints. Only sends the request, never asserts. */
public final class UsersApi {

    private UsersApi() { }

    /** query can be null (no parameters) or e.g. Map.of("search", "USE", "size", "50"). */
    public static ApiResult list(APIRequestContext api, String token, Map<String, String> query) {
        return ApiClient.send(api, "GET", "/api/admin/users", token, null, query);
    }

    /** Same signature as the search() Member 5 added in her own branch, so the two versions merge cleanly. */
    public static ApiResult search(APIRequestContext api, String token, String text) {
        return list(api, token, Map.of("search", text));
    }

    public static ApiResult deactivate(APIRequestContext api, String token, long userId) {
        return ApiClient.send(api, "PATCH", "/api/admin/users/" + userId + "/deactivate", token, null, null);
    }

    public static ApiResult activate(APIRequestContext api, String token, long userId) {
        return ApiClient.send(api, "PATCH", "/api/admin/users/" + userId + "/activate", token, null, null);
    }
}
