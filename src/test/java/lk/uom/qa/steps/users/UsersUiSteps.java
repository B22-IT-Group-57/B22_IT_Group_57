package lk.uom.qa.steps.users;

import com.microsoft.playwright.Locator;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    /**
     * Reads the colour the browser really draws as red, green and blue from 0 to 255.
     * Chrome may answer "rgb(25, 135, 84)" or "color(srgb 0.098 0.529 0.329)" (fractions from 0 to 1).
     */
    private static int[] backgroundColour(Locator element) {
        String css = (String) element.evaluate("e => getComputedStyle(e).backgroundColor");
        Matcher numbers = Pattern.compile("\\d*\\.?\\d+").matcher(css);
        double scale = css.startsWith("color(") ? 255 : 1;
        int[] rgb = new int[3];
        for (int i = 0; i < 3 && numbers.find(); i++) {
            rgb[i] = (int) Math.round(Double.parseDouble(numbers.group()) * scale);
        }
        return rgb;
    }

    // ---------- When ----------

    @When("a guest opens the Users page")
    @When("the admin opens the Users page")
    public void openUsersPage() {
        usersPage().open();
    }

    @When("the admin searches the Users page for the shared name prefix")
    public void searchForSharedPrefix() {
        usersPage().search((String) ctx.data.get("prefix"));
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

    @Then("the active client user should show a green Active badge")
    public void activeBadgeGreen() {
        ClientUser user = TestClients.get(ctx, "activeClient");
        Locator badge = usersPage().statusBadge(user.username());
        assertThat(badge).hasText("Active");
        int[] rgb = backgroundColour(badge);
        assertTrue(rgb[1] > rgb[0] && rgb[1] > rgb[2],
                "The Active badge should be green but its colour is rgb" + java.util.Arrays.toString(rgb));
    }

    @Then("the deactivated client user should show a grey Inactive badge")
    public void inactiveBadgeGrey() {
        ClientUser user = TestClients.get(ctx, "inactiveClient");
        Locator badge = usersPage().statusBadge(user.username());
        assertThat(badge).hasText("Inactive");
        int[] rgb = backgroundColour(badge);
        assertTrue(Math.abs(rgb[0] - rgb[1]) <= 20 && Math.abs(rgb[1] - rgb[2]) <= 20,
                "The Inactive badge should be grey but its colour is rgb" + java.util.Arrays.toString(rgb));
    }

    @Then("Users should be highlighted in the navigation menu")
    public void usersMenuHighlighted() {
        assertThat(usersPage().activeMenuItem()).hasText("Users");
        assertThat(usersPage().activeMenuItem()).hasAttribute("aria-current", "page");
    }
}
