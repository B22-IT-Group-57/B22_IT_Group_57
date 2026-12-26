package lk.uom.qa.steps.common;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Given;
import lk.uom.qa.api.common.AuthApi;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.common.UiSession;

public class AuthSteps {
    private final TestContext ctx;

    public AuthSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the admin is authenticated with the API")
    public void adminApiLogin() {
        ctx.adminToken = loginAdmin().path("token").asText();
    }

    @Given("the client is authenticated with the API")
    public void clientApiLogin() {
        ctx.clientToken = loginClient().path("token").asText();
    }

    @Given("the admin is logged in to the Admin App")
    public void adminUiLogin() {
        JsonNode data = loginAdmin();
        ctx.adminToken = data.path("token").asText();
        UiSession.admin(ctx.page(), data);
    }

    @Given("the client is logged in to the Client App")
    public void clientUiLogin() {
        JsonNode data = loginClient();
        ctx.clientToken = data.path("token").asText();
        UiSession.client(ctx.page(), data);
    }

    private JsonNode loginAdmin() {
        return AuthApi.adminLogin(ctx.api, Config.adminUsername(), Config.adminPassword());
    }

    private JsonNode loginClient() {
        return AuthApi.clientLogin(ctx.api, Config.clientUsername(), Config.clientPassword());
    }
}