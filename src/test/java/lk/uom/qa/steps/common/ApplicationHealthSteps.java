package lk.uom.qa.steps.common;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.common.ApiClient;
import lk.uom.qa.context.TestContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ApplicationHealthSteps {
    private final TestContext ctx;

    public ApplicationHealthSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("I send a health check request")
    public void sendHealthCheck() {
        ctx.lastResponse = ApiClient.send(ctx.api, "GET", "/api/health", null, null, null);
    }

    @Then("the application status should be {string}")
    public void statusShouldBe(String expected) {
        assertEquals(expected, ctx.lastResponse().data().path("status").asText(),
                "Response body: " + ctx.lastResponse().body());
    }
}
