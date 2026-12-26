package lk.uom.qa.steps.common;

import io.cucumber.java.en.Then;
import lk.uom.qa.context.TestContext;

import static org.junit.jupiter.api.Assertions.*;

public class ApiResponseSteps {
    private final TestContext ctx;

    public ApiResponseSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Then("the response status code should be {int}")
    public void statusShouldBe(int expected) {
        assertEquals(expected, ctx.lastResponse().status(),
                "Response body: " + ctx.lastResponse().body());
    }

    @Then("the response should be successful with message {string}")
    public void successWithMessage(String message) {
        assertTrue(ctx.lastResponse().success(), "Response body: " + ctx.lastResponse().body());
        assertEquals(message, ctx.lastResponse().message());
    }

    @Then("the response should fail with message {string}")
    public void failureWithMessage(String message) {
        assertFalse(ctx.lastResponse().success(), "Response body: " + ctx.lastResponse().body());
        assertEquals(message, ctx.lastResponse().message());
    }

    @Then("the response error for {string} should be {string}")
    public void fieldError(String field, String message) {
        assertEquals(message, ctx.lastResponse().error(field),
                "Response body: " + ctx.lastResponse().body());
    }
}