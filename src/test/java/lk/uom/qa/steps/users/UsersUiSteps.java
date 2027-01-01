package lk.uom.qa.steps.users;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.sales.AdminLoginPage;
import lk.uom.qa.pages.users.UsersPage;
import lk.uom.qa.support.users.ClientUser;
import lk.uom.qa.support.users.TestClients;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Steps for the Admin Users page. The Then steps hold all the assertions. */
public class UsersUiSteps {
    /** The pages show dates in Sri Lanka time, e.g. "01 Jan 2027" (SRS 2.5, 6.6.1). */
    private static final DateTimeFormatter PAGE_DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.UK).withZone(ZoneId.of("Asia/Colombo"));

    private final TestContext ctx;

    public UsersUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private UsersPage usersPage() {
        return new UsersPage(ctx.page());
    }

    // ---------- When ----------

    @When("a guest opens the Users page")
    @When("the admin opens the Users page")
    public void openUsersPage() {
        usersPage().open();
    }

    // ---------- Then ----------

    @Then("the Admin login page should be shown")
    public void adminLoginShown() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/login.*"));
        assertThat(new AdminLoginPage(ctx.page()).title()).hasText("Admin Login");
    }

    @Then("the Users table should have the columns Username, Full Name, Email, Registered Date, Status and Action")
    public void tableColumns() {
        assertThat(usersPage().headers())
                .hasText(new String[]{"Username", "Full Name", "Email", "Registered Date", "Status", "Action"});
    }

    @Then("the new client user should be listed with their details, the status Active and a Deactivate action")
    public void newUserListedWithDetails() {
        ClientUser user = TestClients.get(ctx, "client");
        UsersPage page = usersPage();

        assertThat(page.usernameCell(user.username())).hasCount(1);
        assertThat(page.fullName(user.username())).hasText(user.fullName());
        assertThat(page.email(user.username())).hasText(user.email());
        assertThat(page.registeredDate(user.username()))
                .hasText(PAGE_DATE.format(Instant.parse(user.registeredAt())));
        assertThat(page.statusBadge(user.username())).hasText("Active");
        assertThat(page.deactivateButton(user.username())).isVisible();
    }

    @Then("the admin account should not be listed on the Users page")
    public void adminNotListedOnPage() {
        // wait until the list has loaded, then check that no row belongs to the admin
        assertThat(usersPage().rows().first()).isVisible();
        assertThat(usersPage().usernameCell("admin")).hasCount(0);
    }

    @Then("Users should be highlighted in the navigation menu")
    public void usersMenuHighlighted() {
        assertThat(usersPage().activeMenuItem()).hasText("Users");
        assertThat(usersPage().activeMenuItem()).hasAttribute("aria-current", "page");
    }
}
