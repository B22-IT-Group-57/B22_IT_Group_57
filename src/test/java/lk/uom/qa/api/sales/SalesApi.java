package lk.uom.qa.api.sales;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

public final class SalesApi {

    private SalesApi() { }

    public static ApiResult listSales(APIRequestContext api, String token, Map<String, String> query) {
        return ApiClient.send(api, "GET", "/api/admin/sales", token, null, query);
    }

    public static ApiResult sell(APIRequestContext api, String token, Object body) {
        return ApiClient.send(api, "POST", "/api/admin/sales", token, body, null);
    }

    public static ApiResult deleteSale(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "DELETE", "/api/admin/sales/" + id, token, null, null);
    }

    public static ApiResult inStockPlants(APIRequestContext api, String token) {
        return ApiClient.send(api, "GET", "/api/admin/plants/in-stock", token, null, null);
    }
}