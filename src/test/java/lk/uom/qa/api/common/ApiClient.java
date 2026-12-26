package lk.uom.qa.api.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class ApiClient {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ApiClient() { }

    public static ApiResult send(APIRequestContext api, String method, String path,
                                 String token, Object body, Map<String, String> query) {
        RequestOptions options = RequestOptions.create()
                .setMethod(method)
                .setFailOnStatusCode(false)
                .setHeader("Accept", "application/json");

        if (token != null) {
            options.setHeader("Authorization", "Bearer " + token);
        }
        if (body != null) {
            options.setHeader("Content-Type", "application/json");
            // sent as bytes so that deliberately broken JSON arrives unchanged
            options.setData(toJson(body).getBytes(StandardCharsets.UTF_8));
        }
        if (query != null) {
            query.forEach(options::setQueryParam);
        }

        APIResponse response = api.fetch(path, options);
        return new ApiResult(response.status(), parse(response.text()));
    }

    private static String toJson(Object body) {
        if (body instanceof String text) {
            return text;
        }
        try {
            return MAPPER.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not convert the body to JSON", e);
        }
    }

    private static JsonNode parse(String text) {
        try {
            return MAPPER.readTree(text);
        } catch (JsonProcessingException e) {
            return MAPPER.getNodeFactory().textNode(text);   // reply was not JSON
        }
    }
}