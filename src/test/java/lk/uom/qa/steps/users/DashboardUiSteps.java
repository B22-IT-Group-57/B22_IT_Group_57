package lk.uom.qa.steps.users;

import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.users.DashboardPage;
import lk.uom.qa.pages.users.UsersPage;
import lk.uom.qa.support.catalog.CatalogData;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Steps for the Admin Dashboard page. The Then steps hold all the assertions. */
public class DashboardUiSteps {
    /** The page writes counts with thousands separators, e.g. "1,234". */
    private static final NumberFormat COUNT = NumberFormat.getIntegerInstance(Locale.US);

    private final TestContext ctx;
    private final CatalogData plants;   // creates test plants and removes them after the scenario

    public DashboardUiSteps(TestContext ctx, CatalogData plants) {
        this.ctx = ctx;
        this.plants = plants;
    }

    private DashboardPage dashboard() {
        return new DashboardPage(ctx.page());
    }

    // ---------- When ----------

    @When("the admin opens the Dashboard")
    public void openDashboard() {
        dashboard().open();
    }

    @When("the admin notes the Client Users counts shown on the Dashboard")
    public void noteDashboardUserCounts() {
        // the cards show "…" until the numbers have loaded
        Pattern number = Pattern.compile("[\\d,]+");
        assertThat(dashboard().totalUsers()).hasText(number);
        assertThat(dashboard().activeUsers()).hasText(number);
        assertThat(dashboard().inactiveUsers()).hasText(number);

        ctx.data.put("dashboard.total", shown(dashboard().totalUsers()));
        ctx.data.put("dashboard.active", shown(dashboard().activeUsers()));
        ctx.data.put("dashboard.inactive", shown(dashboard().inactiveUsers()));
    }

    @When("the admin notes the Low stock count shown on the Dashboard")
    public void noteLowStock() {
        assertThat(dashboard().lowStock()).hasText(Pattern.compile("[\\d,]+"));
        ctx.data.put("dashboard.lowStock", shown(dashboard().lowStock()));
    }

    @When("plants with a quantity of 0, 4 and 5 have been added")
    public void addPlantsAroundTheLimit() {
        plants.createPlant("Zero", 0, 10.00);
        plants.createPlant("Four", 4, 10.00);
        plants.createPlant("Five", 5, 10.00);
    }

    @When("the admin notes how many users the Users page shows for the filters All, Active and Inactive")
    public void noteUsersPageCounts() {
        UsersPage users = new UsersPage(ctx.page());
        users.open();
        ctx.data.put("page.all", users.totalShown());

        users.filterByStatus("Active");
        ctx.data.put("page.active", users.totalShown());

        users.filterByStatus("Inactive");
        ctx.data.put("page.inactive", users.totalShown());
    }

    // ---------- Then ----------

    @Then("the Dashboard Total, Active and Inactive counts should equal what the Users page showed")
    public void dashboardMatchesUsersPage() {
        assertEquals(ctx.data.get("page.all"), ctx.data.get("dashboard.total"), "Total users");
        assertEquals(ctx.data.get("page.active"), ctx.data.get("dashboard.active"), "Active users");
        assertEquals(ctx.data.get("page.inactive"), ctx.data.get("dashboard.inactive"), "Inactive users");
    }

    @Then("the Dashboard should show one less Active user, one more Inactive user and the same Total")
    public void dashboardUpdatedAfterDeactivation() {
        int total = (int) ctx.data.get("dashboard.total");
        int active = (int) ctx.data.get("dashboard.active");
        int inactive = (int) ctx.data.get("dashboard.inactive");

        assertThat(dashboard().activeUsers()).hasText(COUNT.format(active - 1));
        assertThat(dashboard().inactiveUsers()).hasText(COUNT.format(inactive + 1));
        assertThat(dashboard().totalUsers()).hasText(COUNT.format(total));
    }

    @Then("the Low stock count should be 2 higher, counting the plants with 0 and 4 but not the one with 5")
    public void lowStockCountsBelowFive() {
        int before = (int) ctx.data.get("dashboard.lowStock");
        assertThat(dashboard().lowStock()).hasText(COUNT.format(before + 2));
    }

    /** "1,234" -> 1234 */
    private static int shown(Locator count) {
        try {
            return COUNT.parse(count.textContent().trim()).intValue();
        } catch (java.text.ParseException e) {
            throw new IllegalStateException("The Dashboard did not show a number: " + count.textContent(), e);
        }
    }
}
