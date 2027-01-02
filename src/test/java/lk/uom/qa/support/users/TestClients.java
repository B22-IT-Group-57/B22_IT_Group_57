package lk.uom.qa.support.users;

import com.fasterxml.jackson.databind.node.ObjectNode;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.users.ClientAccountApi;
import lk.uom.qa.api.users.UsersApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.common.Payloads;

/**
 * Creates and prepares client accounts for the Users tests.
 *
 * The app has no "delete user" endpoint (the admin can only activate or deactivate),
 * so these accounts cannot be removed after the test. Every name is unique and starts
 * with "m4", so they never clash with another member's data.
 */
public final class TestClients {

    private TestClients() { }

    /** "m4" + 8 digits from the clock, e.g. m412345678 (10 characters, the limit is 20). */
    public static String uniqueName(String middle) {
        long digits = System.currentTimeMillis() % 100_000_000L;
        return "m4" + middle + String.format("%08d", digits);
    }

    public static ClientUser register(TestContext ctx, String username) {
        ObjectNode body = Payloads.load("users/client_registration.json");
        body.put("username", username);
        body.put("email", username + "@example.com");

        ApiResult result = ClientAccountApi.register(ctx.api, body);
        mustBe(201, result, "register " + username);
        return new ClientUser(result.data().path("id").asLong(), username, body.path("password").asText(),
                result.data().path("fullName").asText(), result.data().path("email").asText(),
                result.data().path("registeredAt").asText());
    }

    public static void deactivate(TestContext ctx, ClientUser user) {
        mustBe(200, UsersApi.deactivate(ctx.api, ctx.adminToken(), user.id()), "deactivate " + user.username());
    }

    public static void activate(TestContext ctx, ClientUser user) {
        mustBe(200, UsersApi.activate(ctx.api, ctx.adminToken(), user.id()), "activate " + user.username());
    }

    /** Reads a client that an earlier step stored in ctx.data. */
    public static ClientUser get(TestContext ctx, String key) {
        Object user = ctx.data.get(key);
        if (user == null) {
            throw new IllegalStateException("No client user stored as '" + key + "'. Add the Given step that creates it.");
        }
        return (ClientUser) user;
    }

    /** A step that only prepares data must not pass silently if the preparation failed. */
    private static void mustBe(int expectedStatus, ApiResult result, String what) {
        if (result.status() != expectedStatus) {
            throw new IllegalStateException("Could not " + what + ": expected " + expectedStatus
                    + " but got " + result.status() + ". Response body: " + result.body());
        }
    }
}
