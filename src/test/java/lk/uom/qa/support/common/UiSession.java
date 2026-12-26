package lk.uom.qa.support.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.microsoft.playwright.Page;

public final class UiSession {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private UiSession() { }

    public static void admin(Page page, JsonNode loginData) {
        inject(page, "qa.admin.session", loginData);
    }

    public static void client(Page page, JsonNode loginData) {
        inject(page, "qa.client.session", loginData);
    }

    private static void inject(Page page, String key, JsonNode loginData) {
        ObjectNode session = MAPPER.createObjectNode();
        session.put("token", loginData.path("token").asText());
        session.put("expiresAt", loginData.path("expiresAt").asText());
        session.put("username", loginData.path("user").path("username").asText());
        session.put("fullName", loginData.path("user").path("fullName").asText());
        try {
            // converted twice: object -> JSON text -> safely quoted JavaScript string
            String value = MAPPER.writeValueAsString(MAPPER.writeValueAsString(session));
            page.addInitScript("window.localStorage.setItem('" + key + "', " + value + ")");
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not build the login session", e);
        }
    }
}