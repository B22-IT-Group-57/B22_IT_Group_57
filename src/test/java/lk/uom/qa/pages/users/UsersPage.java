package lk.uom.qa.pages.users;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Admin User Management page (/admin/users). Finds and clicks things; never asserts. */
public class UsersPage {
    private final Page page;
    private final Locator table;

    public UsersPage(Page page) {
        this.page = page;
        this.table = page.getByTestId("users-table");
    }

    public void open() {
        page.navigate("/admin/users");
    }

    /**
     * Types the text in the search box and clicks the Search button.
     * Returns after the server has answered the search, so the rows on the page are the new result.
     */
    public void search(String text) {
        page.getByTestId("user-search").fill(text);
        page.waitForResponse(
                response -> response.url().contains("/api/admin/users") && response.url().contains("search="),
                () -> page.getByTestId("user-search-button").click());
    }

    /** The "No users found" row that replaces the list when nothing matches. */
    public Locator emptyMessage() {
        return page.getByTestId("users-empty");
    }

    /** The column titles in the table header. */
    public Locator headers() {
        return table.locator("thead th");
    }

    /** Every user row of the current page. */
    public Locator rows() {
        return table.locator("tbody tr[data-id]");
    }

    /** The row of one user, found by the exact username. */
    public Locator row(String username) {
        return rows().filter(new Locator.FilterOptions().setHas(usernameCell(username)));
    }

    /** The username cell(s) with exactly this text. Zero matches means the user is not listed. */
    public Locator usernameCell(String username) {
        return page.locator(".user-username").getByText(username, new Locator.GetByTextOptions().setExact(true));
    }

    public Locator fullName(String username) {
        return row(username).locator(".user-fullname");
    }

    public Locator email(String username) {
        return row(username).locator(".user-email");
    }

    public Locator registeredDate(String username) {
        return row(username).locator(".user-registered");
    }

    public Locator statusBadge(String username) {
        return row(username).locator(".user-status .badge");
    }

    public Locator deactivateButton(String username) {
        return row(username).locator(".btn-deactivate");
    }

    /** The usernames of the listed rows, from top to bottom. */
    @SuppressWarnings("unchecked")
    public java.util.List<String> usernames() {
        return (java.util.List<String>) rows().locator(".user-username")
                .evaluateAll("cells => cells.map(cell => cell.textContent.trim())");
    }

    /** The emails of the listed rows, from top to bottom. */
    @SuppressWarnings("unchecked")
    public java.util.List<String> emails() {
        return (java.util.List<String>) rows().locator(".user-email")
                .evaluateAll("cells => cells.map(cell => cell.textContent.trim())");
    }

    /** The Status dropdown (All, Active, Inactive). */
    public Locator statusFilter() {
        return page.getByTestId("user-status-filter");
    }

    /**
     * The exact registration time (UTC) of every listed user, oldest or newest as they appear.
     * The page shows only the date, but keeps the full time in the cell's title.
     */
    @SuppressWarnings("unchecked")
    public java.util.List<String> registeredTimes() {
        return (java.util.List<String>) rows().locator(".user-registered")
                .evaluateAll("cells => cells.map(cell => cell.title)");
    }

    /** The highlighted item of the left navigation menu. */
    public Locator activeMenuItem() {
        return page.locator("#admin-menu a.nav-link.active");
    }
}
