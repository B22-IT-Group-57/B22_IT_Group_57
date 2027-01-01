package lk.uom.qa.steps.users;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.sales.AdminLoginPage;
import lk.uom.qa.pages.users.UsersPage;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Steps for the Admin Users page. The Then steps hold all the assertions. */
public class UsersUiSteps {
    private final TestContext ctx;

    public UsersUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private UsersPage usersPage() {
        return new UsersPage(ctx.page());
    }

    // ---------- When ----------

    @When("a guest opens the Users page")
    public void guestOpensUsersPage() {
        usersPage().open();
    }

    // ---------- Then ----------

    @Then("the Admin login page should be shown")
    public void adminLoginShown() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/login.*"));
        assertThat(new AdminLoginPage(ctx.page()).title()).hasText("Admin Login");
    }
}
