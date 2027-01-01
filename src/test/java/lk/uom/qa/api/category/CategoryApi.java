package lk.uom.qa.api.category;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

/** Admin Categories endpoints. Sends requests only, never asserts. */
public final class CategoryApi {
    private static final String CATEGORIES = "/api/admin/categories";

    private CategoryApi() { }

    /** query can be null, which sends no parameters. */
    public static ApiResult list(APIRequestContext api, String token, Map<String, String> query) {
        return ApiClient.send(api, "GET", CATEGORIES, token, null, query);
    }

    public static ApiResult mainCategories(APIRequestContext api, String token) {
        return ApiClient.send(api, "GET", CATEGORIES + "/main", token, null, null);
    }

    public static ApiResult getCategory(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "GET", CATEGORIES + "/" + id, token, null, null);
    }

    public static ApiResult createCategory(APIRequestContext api, String token, Object body) {
        return ApiClient.send(api, "POST", CATEGORIES, token, body, null);
    }

    public static ApiResult updateCategory(APIRequestContext api, String token, long id, Object body) {
        return ApiClient.send(api, "PUT", CATEGORIES + "/" + id, token, body, null);
    }

    public static ApiResult deleteCategory(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "DELETE", CATEGORIES + "/" + id, token, null, null);
    }
}
