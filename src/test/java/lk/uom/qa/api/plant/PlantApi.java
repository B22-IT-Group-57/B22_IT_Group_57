package lk.uom.qa.api.plant;

import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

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
}
