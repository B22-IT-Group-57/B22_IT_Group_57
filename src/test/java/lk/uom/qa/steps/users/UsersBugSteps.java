package lk.uom.qa.steps.users;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.users.DashboardPage;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Steps for the known-bug scenarios of the Users and Dashboard module. The Then steps hold all the assertions. */
public class UsersBugSteps {
    private final TestContext ctx;

    public UsersBugSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private DashboardPage dashboard() {
        return new DashboardPage(ctx.page());
    }

    // ---------- When ----------

    @When("the admin clicks View users on the Dashboard")
    public void clickViewUsers() {
        dashboard().viewUsersLink().click();
    }

    // ---------- Then ----------

    @Then("the admin should be taken to the Users page")
    public void takenToUsersPage() {
        assertThat(ctx.page()).hasURL(Pattern.compile("/admin/users/?$"));
        assertThat(ctx.page().getByTestId("page-title")).hasText("Users");
    }
}
