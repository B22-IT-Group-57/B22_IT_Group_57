package lk.uom.qa.steps.users;

import io.cucumber.java.en.Given;
import lk.uom.qa.api.common.ApiResult;
import com.fasterxml.jackson.databind.JsonNode;
import lk.uom.qa.api.common.AuthApi;
import lk.uom.qa.api.users.ClientAccountApi;
import lk.uom.qa.pages.users.ClientSessionPage;
import lk.uom.qa.api.users.UsersApi;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.users.ClientUser;
import lk.uom.qa.support.users.TestClients;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Given steps of the Users module: they only prepare data. */
public class UsersSetupSteps {
    private final TestContext ctx;

    public UsersSetupSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("a new client user is registered")
    public void newClient() {
        ctx.data.put("client", TestClients.register(ctx, TestClients.uniqueName("c")));
    }

    /** The second one is the newest, so it must be the first row of a newest-first list. */
    @Given("two new client users are registered one after the other")
    public void twoNewClients() {
        ctx.data.put("olderClient", TestClients.register(ctx, TestClients.uniqueName("o")));
        ctx.data.put("client", TestClients.register(ctx, TestClients.uniqueName("n")));
    }

    @Given("a new client user whose username contains {string} is registered")
    public void newClientWithText(String text) {
        ctx.data.put("client", TestClients.register(ctx, TestClients.uniqueName(text.toLowerCase())));
    }

    @Given("a new client user is registered and already deactivated")
    public void newInactiveClient() {
        ClientUser user = TestClients.register(ctx, TestClients.uniqueName("c"));
        TestClients.deactivate(ctx, user);
        ctx.data.put("client", user);
    }

    /** Two users with the same name prefix, so one search finds both and the filter can be checked. */
    @Given("one deactivated and one active client user share the same name prefix")
    public void inactiveAndActivePair() {
        String prefix = TestClients.uniqueName("f");
        ClientUser inactive = TestClients.register(ctx, prefix + "i");
        TestClients.deactivate(ctx, inactive);
        ClientUser active = TestClients.register(ctx, prefix + "a");

        ctx.data.put("prefix", prefix);
        ctx.data.put("inactiveClient", inactive);
        ctx.data.put("activeClient", active);
    }

    @Given("the new client user logs in through the API and keeps the token")
    public void clientLogsIn() {
        ClientUser user = TestClients.get(ctx, "client");
        ApiResult login = ClientAccountApi.login(ctx.api, user.username(), user.password());
        // a precondition: if the registered account cannot log in, the test cannot continue
        assertEquals(200, login.status(),
                "The new client could not log in. Response body: " + login.body());
        ctx.data.put("oldToken", login.data().path("token").asText());
    }

    /** The seeded client logs in through the API and the browser keeps that login (only once, see the page object). */
    @Given("the seeded client has logged in to the Client App in the browser")
    public void seededClientLoggedInOnce() {
        JsonNode login = AuthApi.clientLogin(ctx.api, Config.clientUsername(), Config.clientPassword());
        ClientSessionPage page = new ClientSessionPage(ctx.page());
        page.openAsGuest();
        page.storeLogin(login);
    }

    /**
     * Uses the seeded client as "the new client user" of a scenario that needs to log in, and
     * activates it again after the scenario. An account registered through the API cannot log in (BUG-017),
     * so these scenarios use the seeded client to test what they are about: the effect of deactivation.
     */
    @Given("the seeded client account is the client user of this test")
    public void seededClientIsClientUser() {
        ClientUser seeded = findSeededClient();
        ctx.data.put("client", seeded);
        ctx.cleanups.add(() -> UsersApi.activate(ctx.api, ctx.adminToken(), seeded.id()));
    }

    /** Finds the seeded client in the users list. Its password is the one given to the tests as CLIENT_PASSWORD. */
    private ClientUser findSeededClient() {
        String username = Config.clientUsername();
        ApiResult found = UsersApi.search(ctx.api, ctx.adminToken(), username);
        assertEquals(200, found.status(), "Response body: " + found.body());
        for (JsonNode user : found.data().path("content")) {
            if (username.equalsIgnoreCase(user.path("username").asText())) {
                return new ClientUser(user.path("id").asLong(), user.path("username").asText(),
                        Config.clientPassword(), user.path("fullName").asText(),
                        user.path("email").asText(), user.path("registeredAt").asText());
            }
        }
        throw new AssertionError("The client account " + username + " was not found. " + found.body());
    }

    /**
     * Deactivates the client account that is logged in to the browser, and activates it again after the test.
     * The seeded client is used because an account registered through the API cannot log in (BUG-017).
     */
    @Given("the admin has deactivated the client account that is logged in")
    public void adminDeactivatedLoggedInClient() {
        final long userId = findSeededClient().id();
        ApiResult result = UsersApi.deactivate(ctx.api, ctx.adminToken(), userId);
        assertEquals(200, result.status(), "Response body: " + result.body());
        ctx.cleanups.add(() -> UsersApi.activate(ctx.api, ctx.adminToken(), userId));
    }

    @Given("the new client user can open their account with that token")
    public void tokenWorksBeforeDeactivation() {
        ApiResult me = ClientAccountApi.me(ctx.api, (String) ctx.data.get("oldToken"));
        assertEquals(200, me.status(), "Response body: " + me.body());
    }

    @Given("the admin has deactivated the new client user")
    public void adminHasDeactivated() {
        TestClients.deactivate(ctx, TestClients.get(ctx, "client"));
    }

    @Given("the admin has reactivated the new client user")
    public void adminHasReactivated() {
        TestClients.activate(ctx, TestClients.get(ctx, "client"));
    }
}
