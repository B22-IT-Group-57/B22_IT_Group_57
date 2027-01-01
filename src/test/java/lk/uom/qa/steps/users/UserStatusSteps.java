package lk.uom.qa.steps.users;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.common.AuthApi;
import lk.uom.qa.api.users.ClientAccountApi;
import lk.uom.qa.api.users.UsersApi;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.users.ClientUser;
import lk.uom.qa.support.users.TestClients;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Steps for the activate and deactivate endpoints, and for what they do to a client token. */
public class UserStatusSteps {
    private final TestContext ctx;

    public UserStatusSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ---------- When ----------

    @When("the admin deactivates the new client user")
    public void deactivate() {
        ctx.lastResponse = UsersApi.deactivate(ctx.api, ctx.adminToken(), TestClients.get(ctx, "client").id());
    }

    @When("the admin activates the new client user")
    public void activate() {
        ctx.lastResponse = UsersApi.activate(ctx.api, ctx.adminToken(), TestClients.get(ctx, "client").id());
    }

    @When("the admin deactivates the admin account")
    public void deactivateAdmin() {
        // the admin id comes from the login response, so no id is hard-coded
        JsonNode login = AuthApi.adminLogin(ctx.api, Config.adminUsername(), Config.adminPassword());
        long adminId = login.path("user").path("id").asLong();
        ctx.lastResponse = UsersApi.deactivate(ctx.api, ctx.adminToken(), adminId);
    }

    @When("the new client user opens their account with the old token")
    public void openAccountWithOldToken() {
        ctx.lastResponse = ClientAccountApi.me(ctx.api, (String) ctx.data.get("oldToken"));
    }

    // ---------- Then ----------

    @Then("the response should show the new client user as {string}")
    public void responseShowsStatus(String status) {
        ClientUser user = TestClients.get(ctx, "client");
        JsonNode data = ctx.lastResponse().data();
        assertEquals(user.username(), data.path("username").asText(), "Response body: " + ctx.lastResponse().body());
        assertEquals(status, data.path("status").asText(), "Response body: " + ctx.lastResponse().body());
    }

    /** A follow-up GET proves that the change was really saved (or really not made). */
    @Then("the users list should show the new client user as {string}")
    public void listShowsStatus(String status) {
        ClientUser user = TestClients.get(ctx, "client");
        ApiResult list = UsersApi.list(ctx.api, ctx.adminToken(), Map.of("search", user.username()));
        assertEquals(200, list.status(), "Response body: " + list.body());

        String actual = null;
        for (JsonNode listed : list.data().path("content")) {
            if (user.username().equals(listed.path("username").asText())) {
                actual = listed.path("status").asText();
            }
        }
        assertEquals(status, actual, "Status in the users list. Response body: " + list.body());
    }

    @Then("the admin token should still be accepted by the users list")
    public void adminTokenStillWorks() {
        ApiResult list = UsersApi.list(ctx.api, ctx.adminToken(), Map.of("size", "1"));
        assertEquals(200, list.status(), "The admin token stopped working. Response body: " + list.body());
    }

    @Then("the new client user should be able to log in again and open their account")
    public void newLoginWorks() {
        ClientUser user = TestClients.get(ctx, "client");
        ApiResult login = ClientAccountApi.login(ctx.api, user.username(), user.password());
        assertEquals(200, login.status(), "Login after reactivation. Response body: " + login.body());

        String newToken = login.data().path("token").asText();
        assertNotEquals(ctx.data.get("oldToken"), newToken, "The new login returned the old token");

        ApiResult me = ClientAccountApi.me(ctx.api, newToken);
        assertEquals(200, me.status(), "Response body: " + me.body());
    }
}
