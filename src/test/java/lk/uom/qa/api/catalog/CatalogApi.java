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

    public static ApiResult purchase(APIRequestContext api, String token, Object body) {
        return ApiClient.send(api, "POST", "/api/client/purchases", token, body, null);
    }
}