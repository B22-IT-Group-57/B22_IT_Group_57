package lk.uom.qa.steps.account;

import com.fasterxml.jackson.databind.JsonNode;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PageAssertions;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.users.UsersApi;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.account.ClientHeader;
import lk.uom.qa.pages.account.ClientLoginPage;
import lk.uom.qa.pages.account.RegistrationPage;
import lk.uom.qa.pages.catalog.PlantCatalogPage;
import lk.uom.qa.support.common.Payloads;

import java.util.LinkedHashMap;
import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class AccountUiSteps {
    private static final String RED = "rgb(220, 53, 69)";

    private final TestContext ctx;

    public AccountUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("a guest registers on the registration page with valid details")
    public void registerValid() {
        register(newAccount());
    }

    @When("a guest registers on the registration page with a new username of 4 characters")
    public void registerShortestUsername() {
        // users can't be deleted, so a fixed name like "jo_1" would work only once
        long number = System.currentTimeMillis() % (36 * 36 * 36 * 36);
        String username = String.format("%4s", Long.toString(number, 36)).replace(' ', '0');

        Map<String, String> account = newAccount();
        account.put("Username", username);
        register(account);
    }

    @When("a guest registers on the registration page with {string} set to {string}")
    public void registerWithField(String label, String value) {
        Map<String, String> account = newAccount();
        account.put(label, value);
        if (label.equals("Password")) {
            account.put("Confirm Password", value);
        }
        register(account);
    }

    @When("a guest submits the registration page with every field empty")
    public void submitEmpty() {
        RegistrationPage registration = registrationPage();
        registration.open();
        registration.submit();
    }

    @When("a guest types {string} in both password fields on the registration page")
    public void typePasswords(String password) {
        RegistrationPage registration = registrationPage();
        registration.open();
        registration.fill("Password", password);
        registration.fill("Confirm Password", password);
    }

    @Then("the Client login page should show the message {string}")
    public void loginPageMessage(String message) {
        shouldBeOn("/client/login");
        assertThat(new ClientLoginPage(ctx.page()).message()).hasText(message);
    }

    @Then("the registration page should show {string} in red for {string}")
    public void fieldError(String message, String label) {
        assertThat(registrationPage().error(label)).isVisible(
                new LocatorAssertions.IsVisibleOptions().setTimeout(Config.timeoutMs()));
        assertThat(registrationPage().error(label)).hasText(message);
        assertThat(registrationPage().error(label)).hasCSS("color", RED);
    }

    @Then("the guest should stay on the registration page")
    public void stayOnRegistration() {
        shouldBeOn("/client/register");
        assertThat(registrationPage().form()).isVisible();
    }

    @Then("the {string} field should hold {string} but show it masked")
    public void maskedField(String label, String value) {
        assertThat(registrationPage().field(label)).hasValue(value);
        assertThat(registrationPage().field(label)).hasAttribute("type", "password");
    }

    // the shared login step restores the session on every page load, so logout needs a real login
    @Given("the client has logged in on the Client login page")
    public void loginOnPage() {
        ClientLoginPage login = new ClientLoginPage(ctx.page());
        login.open();
        login.login(Config.clientUsername(), Config.clientPassword());
        shouldBeOn("/client/plants");
    }

    @Given("the client is on the Plant Catalog page")
    public void openCatalog() {
        new PlantCatalogPage(ctx.page()).open();
    }

    @When("the client opens the registration page")
    public void clientOpensRegistration() {
        registrationPage().open();
    }

    @When("the client clicks Logout in the header")
    public void clickLogout() {
        header().logout();
    }

    @Then("the client should be on the Plant Catalog page")
    public void onCatalog() {
        shouldBeOn("/client/plants");
    }

    @Then("the registration form should not be shown")
    public void noRegistrationForm() {
        assertThat(registrationPage().form()).isHidden();
    }

    @Then("the Plant Catalog page should show the message {string}")
    public void catalogMessage(String message) {
        assertThat(ctx.page().getByTestId("page-alert").locator(".alert-text")).hasText(message);
    }

    @Then("the header should show the client {string} as logged in")
    public void headerLoggedIn(String username) {
        assertThat(header().username()).hasText(username);
        assertThat(header().myPurchasesLink()).isVisible();
        assertThat(header().logoutButton()).isVisible();
    }

    @Then("the header should show that nobody is logged in")
    public void headerGuest() {
        assertThat(header().loginLink()).isVisible();
        assertThat(header().registerLink()).isVisible();
        assertThat(header().username()).isHidden();
        assertThat(header().myPurchasesLink()).isHidden();
        assertThat(header().logoutButton()).isHidden();
    }

    private Map<String, String> newAccount() {
        JsonNode template = Payloads.load("account/register.json");
        String username = "m5_" + System.currentTimeMillis();

        Map<String, String> account = new LinkedHashMap<>();
        account.put("Full Name", template.path("fullName").asText());
        account.put("Email", username + "@example.com");
        account.put("Username", username);
        account.put("Password", template.path("password").asText());
        account.put("Confirm Password", template.path("confirmPassword").asText());
        return account;
    }

    private void register(Map<String, String> account) {
        ctx.cleanups.add(() -> deactivate(account.get("Username"), account.get("Email")));

        RegistrationPage registration = registrationPage();
        registration.open();
        account.forEach(registration::fill);
        registration.submit();
    }

    // username and email must both match, so existing accounts are never deactivated
    private void deactivate(String username, String email) {
        ApiResult users = UsersApi.search(ctx.api, ctx.adminToken(), email);
        for (JsonNode user : users.data().path("content")) {
            if (user.path("username").asText().equalsIgnoreCase(username)
                    && user.path("email").asText().equalsIgnoreCase(email)) {
                long id = user.path("id").asLong();
                ApiResult result = UsersApi.deactivate(ctx.api, ctx.adminToken(), id);
                if (result.status() != 200) {
                    throw new IllegalStateException("Could not deactivate user " + id + ": " + result.body());
                }
            }
        }
    }

    private void shouldBeOn(String path) {
        assertThat(ctx.page()).hasURL(Config.baseUrl() + path,
                new PageAssertions.HasURLOptions().setTimeout(Config.timeoutMs()));
    }

    private RegistrationPage registrationPage() {
        return new RegistrationPage(ctx.page());
    }

    private ClientHeader header() {
        return new ClientHeader(ctx.page());
    }
}
