package lk.uom.qa.api.catalog;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequestContext;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.api.common.ApiResult;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Client purchasing endpoints (Client token needed). Sends requests only, never asserts. */
public final class PurchaseApi {
    private static final String PURCHASES = "/api/client/purchases";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private PurchaseApi() { }

    public static ApiResult buyInfo(APIRequestContext api, String token, long plantId) {
        return ApiClient.send(api, "GET", "/api/client/plants/" + plantId + "/buy-info", token, null, null);
    }

    /** body can be an ObjectNode/Map, or a String that is sent exactly as written. */
    public static ApiResult purchase(APIRequestContext api, String token, Object body) {
        return ApiClient.send(api, "POST", PURCHASES, token, body, null);
    }

    public static ApiResult myPurchases(APIRequestContext api, String token, Map<String, String> query) {
        return ApiClient.send(api, "GET", PURCHASES, token, null, query);
    }

    /**
     * Sends the same purchase several times at the same moment (TC_M6_API_12).
     * Playwright's request context must not be used from several threads, so this one
     * method uses Java's own HttpClient to send the requests in parallel.
     */
    public static List<ApiResult> purchaseAtTheSameTime(String baseUrl, String token, String body, int times) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + PURCHASES))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + token)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        List<CompletableFuture<HttpResponse<String>>> calls = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            calls.add(client.sendAsync(request, HttpResponse.BodyHandlers.ofString()));
        }

        List<ApiResult> results = new ArrayList<>();
        for (CompletableFuture<HttpResponse<String>> call : calls) {
            HttpResponse<String> response = call.join();
            results.add(new ApiResult(response.statusCode(), parse(response.body())));
        }
        return results;
    }

    private static JsonNode parse(String text) {
        try {
            return MAPPER.readTree(text);
        } catch (JsonProcessingException e) {
            return MAPPER.getNodeFactory().textNode(text);
        }
    }
}
