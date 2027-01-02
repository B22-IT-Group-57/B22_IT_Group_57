package lk.uom.qa.api.plant;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.util.Map;

public final class PlantApi {

    private PlantApi() { }

    public static ApiResult createPlant(APIRequestContext api, String token, Object body) {
        return ApiClient.send(api, "POST", "/api/admin/plants", token, body, null);
    }

    public static ApiResult deletePlant(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "DELETE", "/api/admin/plants/" + id, token, null, null);
    }

    public static ApiResult getPlant(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "GET", "/api/admin/plants/" + id, token, null, null);
    }

    /** query can be null, which sends no parameters. */
    public static ApiResult listPlants(APIRequestContext api, String token, Map<String, String> query) {
        return ApiClient.send(api, "GET", "/api/admin/plants", token, null, query);
    }

    public static ApiResult updatePlant(APIRequestContext api, String token, long id, Object body) {
        return ApiClient.send(api, "PUT", "/api/admin/plants/" + id, token, body, null);
    }

    public static ApiResult subCategories(APIRequestContext api, String token) {
        return ApiClient.send(api, "GET", "/api/admin/categories/sub", token, null, null);
    }
}
