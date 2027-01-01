package lk.uom.qa.steps.users;

import io.cucumber.java.en.Given;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.users.ClientAccountApi;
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
