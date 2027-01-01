package lk.uom.qa.api.catalog;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Endpoints the catalog tests need only to PREPARE and CLEAN UP data
 * (categories, plants, sales, a second client). They are not under test here.
 * Sends requests only, never asserts.
 */
public final class CatalogSetupApi {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private CatalogSetupApi() { }

    // ---- categories (Admin) ----

    public static ApiResult createCategory(APIRequestContext api, String token, Object body) {
        return ApiClient.send(api, "POST", "/api/admin/categories", token, body, null);
    }

    public static ApiResult deleteCategory(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "DELETE", "/api/admin/categories/" + id, token, null, null);
    }

    // ---- plants (Admin) ----

    public static ApiResult createPlant(APIRequestContext api, String token, Object body) {
        return ApiClient.send(api, "POST", "/api/admin/plants", token, body, null);
    }

    public static ApiResult getPlant(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "GET", "/api/admin/plants/" + id, token, null, null);
    }

    public static ApiResult updatePlant(APIRequestContext api, String token, long id, Object body) {
        return ApiClient.send(api, "PUT", "/api/admin/plants/" + id, token, body, null);
    }

    public static ApiResult deletePlant(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "DELETE", "/api/admin/plants/" + id, token, null, null);
    }

    // ---- sales (Admin) ----

    public static ApiResult sales(APIRequestContext api, String token, Map<String, String> query) {
        return ApiClient.send(api, "GET", "/api/admin/sales", token, null, query);
    }

    public static ApiResult deleteSale(APIRequestContext api, String token, long id) {
        return ApiClient.send(api, "DELETE", "/api/admin/sales/" + id, token, null, null);
    }

    // ---- a second client account ----

    /**
     * Registers a Client account. The request carries "X-Requested-With: XMLHttpRequest" like the
     * Registration page does: without it the new account cannot log in (BUG-017), and the tests
     * here need a second client that can log in. ApiClient cannot add extra headers, so this one
     * request is built here.
     */
    public static ApiResult registerClient(APIRequestContext api, Object body) {
        try {
            RequestOptions options = RequestOptions.create()
                    .setMethod("POST")
                    .setFailOnStatusCode(false)
                    .setHeader("Accept", "application/json")
                    .setHeader("Content-Type", "application/json")
                    .setHeader("X-Requested-With", "XMLHttpRequest")
                    .setData(MAPPER.writeValueAsString(body).getBytes(StandardCharsets.UTF_8));
            APIResponse response = api.fetch("/api/client/public/auth/register", options);
            return new ApiResult(response.status(), parse(response.text()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not convert the registration body to JSON", e);
        }
    }

    private static JsonNode parse(String text) {
        try {
            return MAPPER.readTree(text);
        } catch (JsonProcessingException e) {
            return MAPPER.getNodeFactory().textNode(text);
        }
    }
}
