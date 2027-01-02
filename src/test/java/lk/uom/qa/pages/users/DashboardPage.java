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

    /** The app name in the green bar at the top of every Admin page. */
    public Locator headerBrand() {
        return page.locator("header.admin-topbar .navbar-brand");
    }

    /** The "View users" link at the bottom of the Client Users card. */
    public Locator viewUsersLink() {
        return page.getByTestId("dashboard-link-users");
    }

    /** Plants card: plants with a quantity below 5. */
    public Locator lowStock() {
        return page.getByTestId("dashboard-low-stock");
    }

    /** Sales card: number of sales. */
    public Locator totalSales() {
        return page.getByTestId("dashboard-total-sales");
    }

    /** Sales card: money from all sales. */
    public Locator totalRevenue() {
        return page.getByTestId("dashboard-total-revenue");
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
