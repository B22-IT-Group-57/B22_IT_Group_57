package lk.uom.qa.api.catalog;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

public final class CatalogApi {

    private CatalogApi() { }

    public static ApiResult categories(APIRequestContext api) {
        return ApiClient.send(api, "GET", "/api/client/public/categories", null, null, null);
    }

    public static ApiResult search(APIRequestContext api, String text) {
        return ApiClient.send(api, "GET", "/api/client/public/plants", null, null,
                Map.of("search", text));
    }

    public static ApiResult createPlant(APIRequestContext api, String token, Object body) {
        return ApiClient.send(api, "POST", "/api/admin/plants", token, body, null);
    }

    public static ApiResult deletePlant(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "DELETE", "/api/admin/plants/" + id, token, null, null);
    }
}