package lk.uom.qa.pages.users;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * The Client App login page as seen after a deactivated client was sent back to it,
 * and the login the browser keeps. Finds things; never asserts.
 */
public class ClientSessionPage {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Page page;

    public ClientSessionPage(Page page) {
        this.page = page;
    }

    /** Opens a Client App page as a Guest, so the browser has a page to keep a login in. */
    public void openAsGuest() {
        page.navigate("/client/plants");
    }

    /**
     * Puts a real login into the browser once. The shared login step cannot be used here: it re-applies
     * the login on every page load, so it would undo the logout this test wants to see.
     */
    public void storeLogin(JsonNode loginData) {
        ObjectNode session = MAPPER.createObjectNode();
        session.put("token", loginData.path("token").asText());
        session.put("expiresAt", loginData.path("expiresAt").asText());
        session.put("username", loginData.path("user").path("username").asText());
        session.put("fullName", loginData.path("user").path("fullName").asText());
        page.evaluate("value => window.localStorage.setItem('qa.client.session', value)", session.toString());
    }

    public Locator title() {
        return page.getByTestId("login-title");
    }

    public Locator alert() {
        return page.getByTestId("login-alert");
    }

    /** The login the browser still keeps for the Client App; null when the client is logged out. */
    public String storedLogin() {
        return (String) page.evaluate("() => window.localStorage.getItem('qa.client.session')");
    }
}
