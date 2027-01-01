package lk.uom.qa.api.catalog;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

/** Public Plant Catalog endpoints (no token needed). Sends requests only, never asserts. */
public final class CatalogApi {
    private static final String PLANTS = "/api/client/public/plants";

    private CatalogApi() { }

    public static ApiResult categories(APIRequestContext api) {
        return ApiClient.send(api, "GET", "/api/client/public/categories", null, null, null);
    }

    /** GET the catalog with any query parameters (page, size, sortBy, sortDir, categoryId, search). */
    public static ApiResult plants(APIRequestContext api, Map<String, String> query) {
        return ApiClient.send(api, "GET", PLANTS, null, null, query);
    }

    public static ApiResult search(APIRequestContext api, String text) {
        return plants(api, Map.of("search", text));
    }

    public static ApiResult plantById(APIRequestContext api, long id) {
        return ApiClient.send(api, "GET", PLANTS + "/" + id, null, null, null);
    }
}
