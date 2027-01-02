package lk.uom.qa.steps.account;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.account.AccountApi;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.common.AuthApi;
import lk.uom.qa.api.users.UsersApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.common.Payloads;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccountSteps {
    private final TestContext ctx;

    public AccountSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ---------- Registration: TC 01 to 07 ----------

    @When("a guest registers a client account with valid details")
    public void registerValid() {
        register(newAccount());
    }

    @When("a guest registers a client account with an empty body")
    public void registerEmpty() {
        register(Map.of());
    }

    @When("a guest registers a client account with {string} set to {string}")
    public void registerWithField(String field, String value) {
        ObjectNode body = newAccount();
        body.put(field, value);
        if (field.equals("password")) {
            body.put("confirmPassword", value);   // keep both the same, so only the password rule fails
        }
        register(body);
    }

    @Given("a client account is already registered")
    public void alreadyRegistered() {
        register(newAccount());
        requireStatus(201);
    }

    @When("a guest registers with the same username in upper case and a different email")
    public void registerSameUsername() {
        ObjectNode body = account().deepCopy();
        body.put("username", username().toUpperCase());
        body.put("email", "other_" + username() + "@example.com");
        register(body);
    }

    @Then("the registered account should have the submitted details")
    public void submittedDetails() {
        JsonNode sent = account();
        JsonNode saved = ctx.lastResponse().data();
        assertTrue(saved.path("id").asLong() > 0, bodyText());
        assertEquals(sent.path("fullName").asText(), saved.path("fullName").asText(), bodyText());
        assertEquals(sent.path("username").asText(), saved.path("username").asText(), bodyText());
        assertEquals(sent.path("email").asText(), saved.path("email").asText(), bodyText());
    }

    @Then("the registered account should be an active client")
    public void activeClient() {
        JsonNode saved = ctx.lastResponse().data();
        assertEquals("CLIENT", saved.path("role").asText(), bodyText());
        assertEquals("ACTIVE", saved.path("status").asText(), bodyText());
        assertTrue(saved.path("registeredAt").asText().endsWith("Z"), bodyText());   // UTC time
    }

    @Then("the registration response should not contain a token or password")
    public void noTokenOrPassword() {
        JsonNode saved = ctx.lastResponse().data();
        assertFalse(saved.has("token"), bodyText());
        assertFalse(saved.has("password"), bodyText());
    }

    @Then("the registered account should be in the admin user list")
    public void inUserList() {
        accountCount(1);
    }

    @Then("the number of accounts with that username should be {int}")
    public void accountCount(int expected) {
        ApiResult users = UsersApi.search(ctx.api, ctx.adminToken(), username());
        assertEquals(200, users.status(), "Response body: " + users.body());
        assertEquals(expected, users.data().path("content").size(), "Response body: " + users.body());
    }

    @Then("{string} should be the only field with an error")
    public void onlyOneFieldError(String field) {
        JsonNode errors = ctx.lastResponse().body().path("errors");
        assertEquals(1, errors.size(), bodyText());
        assertTrue(errors.has(field), bodyText());
    }

    // ---------- Logout: TC 08 to 11 ----------

    @Given("the client has already logged out through the API")
    public void alreadyLoggedOut() {
        ctx.lastResponse = AccountApi.logout(ctx.api, ctx.clientToken());
        requireStatus(200);
    }

    @When("the client logs out through the API")
    public void clientLogsOut() {
        ctx.lastResponse = AccountApi.logout(ctx.api, ctx.clientToken());
    }

    @When("a guest calls the client logout API without a token")
    public void guestLogsOut() {
        ctx.lastResponse = AccountApi.logout(ctx.api, null);
    }

    @When("the admin calls the client logout API")
    public void adminCallsClientLogout() {
        ctx.lastResponse = AccountApi.logout(ctx.api, ctx.adminToken());
    }

    // ---------- Account details: TC 12 to 15 (and the end of 07) ----------

    @Given("the registered client is logged in")
    public void registeredClientLogsIn() {
        JsonNode login = assertDoesNotThrow(
                () -> AuthApi.clientLogin(ctx.api, username(), account().path("password").asText()),
                "The registered client should be able to log in");
        ctx.clientToken = login.path("token").asText();
    }

    @Given("the admin has deactivated the registered client")
    public void adminDeactivates() {
        ctx.lastResponse = UsersApi.deactivate(ctx.api, ctx.adminToken(), (Long) ctx.data.get("accountId"));
        requireStatus(200);
    }

    @When("the client requests their account details")
    public void clientRequestsDetails() {
        ctx.lastResponse = AccountApi.me(ctx.api, ctx.clientToken());
    }

    @When("a guest requests the client account details without a token")
    public void guestRequestsDetails() {
        ctx.lastResponse = AccountApi.me(ctx.api, null);
    }

    @When("the admin requests the client account details")
    public void adminRequestsDetails() {
        ctx.lastResponse = AccountApi.me(ctx.api, ctx.adminToken());
    }

    @Then("the account detail {string} should be {string}")
    public void accountDetail(String field, String expected) {
        assertEquals(expected, ctx.lastResponse().data().path(field).asText(), bodyText());
    }

    @Then("the account registration time should be in UTC")
    public void registrationTimeUtc() {
        assertTrue(ctx.lastResponse().data().path("registeredAt").asText().endsWith("Z"), bodyText());
    }

    @Then("the account details should not contain a password")
    public void noPassword() {
        assertFalse(ctx.lastResponse().data().has("password"), bodyText());
    }

    @Then("the account response should contain no data")
    public void noData() {
        JsonNode data = ctx.lastResponse().data();
        assertTrue(data.isMissingNode() || data.isNull(), bodyText());
    }

    // ---------- Helpers ----------

    /** A valid body with a new username and email each time. */
    private ObjectNode newAccount() {
        String username = "m5_" + System.currentTimeMillis();   // usernames must be 4 to 20 characters
        ObjectNode body = Payloads.load("account/register.json");
        body.put("username", username);
        body.put("email", username + "@example.com");
        ctx.data.put("account", body);
        return body;
    }

    /** Sends the request. If an account was created, the clean-up deactivates it. */
    private void register(Object body) {
        ctx.lastResponse = AccountApi.register(ctx.api, body);
        if (ctx.lastResponse().status() == 201) {
            long id = ctx.lastResponse().data().path("id").asLong();
            ctx.data.put("accountId", id);
            ctx.cleanups.add(() -> deactivate(id));
        }
    }

    /** Users can't be deleted, so we deactivate them. 409 means the user is already inactive. */
    private void deactivate(long id) {
        ApiResult result = UsersApi.deactivate(ctx.api, ctx.adminToken(), id);
        if (result.status() != 200 && result.status() != 409) {
            throw new IllegalStateException("Could not deactivate user " + id + ": " + result.body());
        }
    }

    /** Stops the test early when a Given step did not work. */
    private void requireStatus(int expected) {
        if (ctx.lastResponse().status() != expected) {
            throw new IllegalStateException("Test setup failed. " + bodyText());
        }
    }

    private ObjectNode account() {
        return (ObjectNode) ctx.data.get("account");
    }

    private String username() {
        return account().path("username").asText();
    }

    private String bodyText() {
        return "Response body: " + ctx.lastResponse().body();
    }
}
