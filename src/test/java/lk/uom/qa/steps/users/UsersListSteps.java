package lk.uom.qa.steps.users;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.users.UsersApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.users.ClientUser;
import lk.uom.qa.support.users.TestClients;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Steps for GET /api/admin/users. The Then steps hold all the assertions. */
public class UsersListSteps {
    private final TestContext ctx;

    public UsersListSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ---------- When ----------

    @When("the admin requests the users list without any query parameters")
    public void adminListsDefault() {
        ctx.lastResponse = UsersApi.list(ctx.api, ctx.adminToken(), null);
    }

    @When("a guest requests the users list")
    public void guestLists() {
        ctx.lastResponse = UsersApi.list(ctx.api, null, null);
    }

    @When("the client requests the users list")
    public void clientLists() {
        ctx.lastResponse = UsersApi.list(ctx.api, ctx.clientToken(), null);
    }

    @When("the admin searches the users list for {string}")
    public void adminSearches(String text) {
        ctx.lastResponse = UsersApi.list(ctx.api, ctx.adminToken(), Map.of("search", text, "size", "100"));
    }

    @When("the admin lists users with status {string} and the shared name prefix")
    public void adminFiltersByStatus(String status) {
        ctx.lastResponse = UsersApi.list(ctx.api, ctx.adminToken(),
                Map.of("status", status, "search", (String) ctx.data.get("prefix"), "size", "100"));
    }

    @When("the admin requests the users list with size {int}")
    public void adminListsWithSize(int size) {
        ctx.lastResponse = UsersApi.list(ctx.api, ctx.adminToken(), Map.of("size", String.valueOf(size)));
    }

    // ---------- Then: paging and order ----------

    @Then("the users page should be {int} with size {int} and at most {int} users")
    public void paging(int page, int size, int maxUsers) {
        JsonNode data = ctx.lastResponse().data();
        assertEquals(page, data.path("page").asInt(), body());
        assertEquals(size, data.path("size").asInt(), body());
        assertTrue(users().size() <= maxUsers, "More than " + maxUsers + " users returned. " + body());
    }

    @Then("the users should be ordered by registration time, newest first")
    public void newestFirst() {
        JsonNode users = users();
        assertTrue(users.size() > 1, "Need at least 2 users to check the order. " + body());
        for (int i = 1; i < users.size(); i++) {
            Instant before = Instant.parse(users.get(i - 1).path("registeredAt").asText());
            Instant after = Instant.parse(users.get(i).path("registeredAt").asText());
            assertFalse(before.isBefore(after),
                    "User " + i + " is newer than the user above it. " + body());
        }
    }

    @Then("every listed user should be a client with all the user fields")
    public void everyUserHasFields() {
        assertTrue(users().size() > 0, "The list is empty. " + body());
        for (JsonNode user : users()) {
            assertTrue(user.path("id").isNumber(), "id is missing. " + user);
            assertFalse(user.path("username").asText().isBlank(), "username is missing. " + user);
            assertFalse(user.path("fullName").asText().isBlank(), "fullName is missing. " + user);
            assertFalse(user.path("email").asText().isBlank(), "email is missing. " + user);
            assertEquals("CLIENT", user.path("role").asText(), "role. " + user);
            assertTrue(user.path("status").asText().matches("ACTIVE|INACTIVE"), "status. " + user);
            assertTrue(user.path("registeredAt").asText().endsWith("Z"), "registeredAt must be UTC. " + user);
        }
    }

    @Then("the new client user should be the first user in the list")
    public void newUserIsFirst() {
        ClientUser expected = TestClients.get(ctx, "client");
        assertEquals(expected.username(), users().get(0).path("username").asText(), body());
    }

    @Then("the admin account should not be in the users list")
    public void adminNotListed() {
        for (JsonNode user : users()) {
            assertNotEquals("ADMIN", user.path("role").asText(), "An admin account is listed. " + user);
            assertNotEquals("admin", user.path("username").asText().toLowerCase(), "The admin is listed. " + user);
        }
    }

    // ---------- Then: search and filter ----------

    @Then("every listed user should contain {string} in the username or email")
    public void everyUserMatchesSearch(String text) {
        assertTrue(users().size() > 0, "The list is empty. " + body());
        for (JsonNode user : users()) {
            String found = (user.path("username").asText() + " " + user.path("email").asText()).toLowerCase();
            assertTrue(found.contains(text.toLowerCase()), "'" + text + "' not found in " + user);
        }
    }

    @Then("the new client user should be in the users list")
    public void newUserListed() {
        assertTrue(isListed(TestClients.get(ctx, "client")), "The new client is not in the list. " + body());
    }

    @Then("every listed user should have status {string}")
    public void everyUserHasStatus(String status) {
        assertTrue(users().size() > 0, "The list is empty. " + body());
        for (JsonNode user : users()) {
            assertEquals(status, user.path("status").asText(), "Wrong status. " + user);
        }
    }

    @Then("the deactivated client user should be in the users list")
    public void inactiveListed() {
        assertTrue(isListed(TestClients.get(ctx, "inactiveClient")), "Inactive user missing. " + body());
    }

    @Then("the active client user should not be in the users list")
    public void activeNotListed() {
        assertFalse(isListed(TestClients.get(ctx, "activeClient")), "Active user should be filtered out. " + body());
    }

    // ---------- Then: errors ----------

    @Then("no user data should be returned")
    public void noData() {
        JsonNode data = ctx.lastResponse().body().path("data");
        assertTrue(data.isMissingNode() || data.isNull(), "data should not be returned. " + body());
    }

    // ---------- helpers ----------

    private JsonNode users() {
        return ctx.lastResponse().data().path("content");
    }

    private boolean isListed(ClientUser user) {
        for (JsonNode listed : users()) {
            if (user.username().equals(listed.path("username").asText())) {
                return true;
            }
        }
        return false;
    }

    private String body() {
        return "Response body: " + ctx.lastResponse().body();
    }
}
