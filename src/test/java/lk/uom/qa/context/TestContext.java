package lk.uom.qa.context;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import lk.uom.qa.api.common.ApiResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestContext {
    public APIRequestContext api;          // sends API requests
    public BrowserContext browserContext;  // UI scenarios only
    public Page page;                      // UI scenarios only
    public String adminToken;
    public String clientToken;
    public ApiResult lastResponse;         // the latest reply, checked by "Then" steps
    public final List<Runnable> cleanups = new ArrayList<>();  // undo what the test created
    public final Map<String, Object> data = new HashMap<>();   // e.g. "Plant A" -> 17

    public Page page() {
        return require(page, "Scenario is not tagged @ui");
    }

    public String adminToken() {
        return require(adminToken, "Admin is not logged in");
    }

    public String clientToken() {
        return require(clientToken, "Client is not logged in");
    }

    public ApiResult lastResponse() {
        return require(lastResponse, "No API response captured yet");
    }

    private static <T> T require(T value, String message) {
        if (value == null) {
            throw new IllegalStateException(message);
        }
        return value;
    }
}