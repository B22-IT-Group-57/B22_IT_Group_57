package lk.uom.qa.steps.common;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import lk.uom.qa.config.Config;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

public class ApplicationHealthSteps {

    private String applicationUrl;
    private HttpResponse<String> response;

    @Given("the application URL is configured")
    public void theApplicationUrlIsConfigured() {

        applicationUrl = Config.baseUrl();

        assertNotNull(applicationUrl,
                "Application URL has not been configured");

        assertFalse(applicationUrl.isBlank(),
                "Application URL cannot be empty");
    }

    @When("I send a request to the application")
    public void iSendARequestToTheApplication()
            throws IOException, InterruptedException {

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(applicationUrl + "/api/health"))
                .GET()
                .build();

        response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    @Then("the application should respond successfully")
    public void theApplicationShouldRespondSuccessfully() {

        assertNotNull(response, "No HTTP response received");

        assertTrue(
                response.statusCode() >= 200 &&
                        response.statusCode() < 300,
                "Application returned HTTP status: "
                        + response.statusCode()
        );
    }
}