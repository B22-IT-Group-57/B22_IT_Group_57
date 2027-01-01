package lk.uom.qa.pages.users;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Admin Dashboard (/admin/dashboard): the four summary cards. Finds things; never asserts. */
public class DashboardPage {
    private final Page page;

    public DashboardPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate("/admin/dashboard");
    }

    /** Plants card: plants with a quantity below 5. */
    public Locator lowStock() {
        return page.getByTestId("dashboard-low-stock");
    }

    /** Client Users card: all client accounts. */
    public Locator totalUsers() {
        return page.getByTestId("dashboard-total-users");
    }

    /** Client Users card: Active accounts. */
    public Locator activeUsers() {
        return page.getByTestId("dashboard-active-users");
    }

    /** Client Users card: Inactive accounts. */
    public Locator inactiveUsers() {
        return page.getByTestId("dashboard-inactive-users");
    }
}
