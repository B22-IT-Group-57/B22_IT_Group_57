package lk.uom.qa.steps.users;

import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.sales.AdminLoginPage;
import lk.uom.qa.pages.catalog.MyPurchasesPage;
import lk.uom.qa.pages.users.ClientSessionPage;
import lk.uom.qa.pages.users.ConfirmDialog;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    @When("the admin searches the Users page for {string}")
    public void searchUsersPage(String text) {
        usersPage().search(text);
    }

    @When("the admin sets the Status filter of the Users page to {string}")
    public void setStatusFilter(String status) {
        usersPage().filterByStatus(status);
    }

    @When("the admin clicks Deactivate for the new client user")
    public void clickDeactivateForNewUser() {
        usersPage().clickDeactivate(TestClients.get(ctx, "client").username());
    }

    @When("the admin confirms the deactivation")
    public void confirmDeactivation() {
        new ConfirmDialog(ctx.page()).confirmButton().click();
    }

    @When("the admin clicks Activate for the new client user")
    public void clickActivateForNewUser() {
        usersPage().clickActivate(TestClients.get(ctx, "client").username());
    }

    @When("the deactivated client opens the My Purchases page")
    public void deactivatedClientOpensMyPurchases() {
        new MyPurchasesPage(ctx.page()).open();
    }

    @When("the admin cancels the deactivation")
    public void cancelDeactivation() {
        new ConfirmDialog(ctx.page()).cancelButton().click();
    }

    // ---------- Then ----------

    @Then("the prompt should close and no message should be shown")
    public void promptClosedNoMessage() {
        assertThat(new ConfirmDialog(ctx.page()).dialog()).isHidden();
        assertThat(usersPage().alert()).not().isVisible();
    }

    @Then("the client should be logged out and sent to the Client login page with the message {string}")
    public void clientLoggedOutWithMessage(String message) {
        ClientSessionPage login = new ClientSessionPage(ctx.page());
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/client/login.*"));
        assertThat(login.title()).isVisible();
        assertThat(login.alert()).hasText(message);
        assertNull(login.storedLogin(), "The client should no longer be logged in, but a login is still stored");
    }

    @Then("no confirmation prompt should have been shown")
    public void noPromptShown() {
        assertThat(new ConfirmDialog(ctx.page()).dialog()).isHidden();
    }

    @Then("the new client user should be shown as Active with a Deactivate action")
    public void newUserNowActive() {
        newUserStillActive();
    }

    @Then("the new client user should still be shown as Active with a Deactivate action")
    public void newUserStillActive() {
        String username = TestClients.get(ctx, "client").username();
        assertThat(usersPage().statusBadge(username)).hasText("Active");
        assertThat(usersPage().deactivateButton(username)).isVisible();
        assertThat(usersPage().row(username).locator(".btn-activate")).hasCount(0);
    }

    @Then("the page should show the message {string}")
    public void pageShowsMessage(String message) {
        assertThat(usersPage().alert()).hasText(message);
    }

    @Then("the new client user should be shown as Inactive with an Activate action")
    public void newUserShownInactive() {
        String username = TestClients.get(ctx, "client").username();
        assertThat(usersPage().statusBadge(username)).hasText("Inactive");
        assertThat(usersPage().row(username).locator(".btn-activate")).isVisible();
        assertThat(usersPage().row(username).locator(".btn-deactivate")).hasCount(0);
    }

    @Then("the deactivation prompt should ask about the new client user with Cancel and Deactivate buttons")
    public void deactivationPrompt() {
        ConfirmDialog dialog = new ConfirmDialog(ctx.page());
        String username = TestClients.get(ctx, "client").username();

        assertThat(dialog.dialog()).isVisible();
        assertThat(dialog.title()).hasText("Deactivate user");
        assertThat(dialog.message()).hasText("Are you sure you want to deactivate " + username + "?");
        assertThat(dialog.cancelButton()).hasText("Cancel");
        assertThat(dialog.confirmButton()).hasText("Deactivate");
    }

    @Then("only Inactive users should be listed, each with an Activate action")
    public void onlyInactiveListed() {
        UsersPage page = usersPage();
        assertThat(page.rows().first()).isVisible();
        int listed = page.rows().count();
        assertThat(page.badges("status-inactive")).hasCount(listed);
        assertThat(page.activateButtons()).hasCount(listed);
        assertThat(page.deactivateButtons()).hasCount(0);
    }

    @Then("the deactivated client user should be in the list")
    public void inactiveUserInList() {
        assertThat(usersPage().usernameCell(TestClients.get(ctx, "inactiveClient").username())).hasCount(1);
    }

    @Then("the active client user should not be in the list")
    public void activeUserNotInList() {
        assertThat(usersPage().usernameCell(TestClients.get(ctx, "activeClient").username())).hasCount(0);
    }

    @Then("every user on the page should contain {string} in the username or email")
    public void everyRowMatchesSearch(String text) {
        assertThat(usersPage().rows().first()).isVisible();
        java.util.List<String> usernames = usersPage().usernames();
        java.util.List<String> emails = usersPage().emails();
        for (int i = 0; i < usernames.size(); i++) {
            String found = (usernames.get(i) + " " + emails.get(i)).toLowerCase();
            assertTrue(found.contains(text.toLowerCase()),
                    "'" + text + "' was not found in " + usernames.get(i) + " / " + emails.get(i));
        }
    }

    @Then("the message {string} should be shown instead of the users")
    public void noUsersMessage(String message) {
        assertThat(usersPage().emptyMessage()).hasText(message);
        assertThat(usersPage().rows()).hasCount(0);
    }

    @Then("the new client user should be shown in the search result")
    public void newUserInResult() {
        assertThat(usersPage().usernameCell(TestClients.get(ctx, "client").username())).hasCount(1);
    }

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

    @Then("the Status filter should show All")
    public void statusFilterIsAll() {
        assertThat(usersPage().statusFilter()).hasValue("ALL");
    }

    @Then("the users should be listed with the newest registration first")
    public void newestFirst() {
        ClientUser newest = TestClients.get(ctx, "client");
        ClientUser older = TestClients.get(ctx, "olderClient");

        // wait for the list, then read the real registration times from the rows
        assertThat(usersPage().row(newest.username())).isVisible();
        java.util.List<String> times = usersPage().registeredTimes();
        assertTrue(times.size() >= 2, "Need at least two users to check the order: " + times);
        for (int i = 1; i < times.size(); i++) {
            assertFalse(Instant.parse(times.get(i - 1)).isBefore(Instant.parse(times.get(i))),
                    "Row " + (i + 1) + " is newer than the row above it: " + times);
        }

        java.util.List<String> names = usersPage().usernames();
        assertTrue(names.indexOf(newest.username()) < names.indexOf(older.username()),
                "The newer client should be listed above the older one: " + names);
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
