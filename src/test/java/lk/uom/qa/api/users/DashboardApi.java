package lk.uom.qa.api.users;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

/**
 * The dashboard summary, plus the list endpoints it is compared with.
 * The list calls are read-only and are used only to work out the expected counts.
 */
public final class DashboardApi {

    private DashboardApi() { }

    public static ApiResult summary(APIRequestContext api, String token) {
        return ApiClient.send(api, "GET", "/api/admin/dashboard/summary", token, null, null);
    }

    public static ApiResult mainCategories(APIRequestContext api, String token) {
        return ApiClient.send(api, "GET", "/api/admin/categories/main", token, null, null);
    }

    public static ApiResult subCategories(APIRequestContext api, String token) {
        return ApiClient.send(api, "GET", "/api/admin/categories/sub", token, null, null);
    }

    public static ApiResult plants(APIRequestContext api, String token, int page, int size) {
        return ApiClient.send(api, "GET", "/api/admin/plants", token, null, paging(page, size));
    }

    public static ApiResult sales(APIRequestContext api, String token, int page, int size) {
        return ApiClient.send(api, "GET", "/api/admin/sales", token, null, paging(page, size));
    }

    private static Map<String, String> paging(int page, int size) {
        return Map.of("page", String.valueOf(page), "size", String.valueOf(size));
    }
}
