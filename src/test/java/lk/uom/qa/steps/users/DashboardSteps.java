package lk.uom.qa.steps.users;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.users.DashboardApi;
import lk.uom.qa.api.users.UsersApi;
import lk.uom.qa.context.TestContext;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Dashboard summary steps.
 *
 * All six members share one database, so I cannot fix the expected numbers in advance
 * (for example "4 plants"). Instead each Then step asks the list endpoints for the real
 * data and works out what the dashboard should show. This is step 5 of TC_M4_API_14.
 */
public class DashboardSteps {
    private static final int LOW_STOCK_BELOW = 5;   // SRS 6.2: quantity below 5 is Low stock
    private static final int PAGE_SIZE = 100;       // SRS 4.8: the largest page size

    private final TestContext ctx;

    public DashboardSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("the admin requests the dashboard summary")
    public void adminRequestsSummary() {
        ctx.lastResponse = DashboardApi.summary(ctx.api, ctx.adminToken());
    }

    @When("the client requests the dashboard summary")
    public void clientRequestsSummary() {
        ctx.lastResponse = DashboardApi.summary(ctx.api, ctx.clientToken());
    }

    @Then("the dashboard category counts should match the category lists")
    public void categoryCounts() {
        JsonNode categories = summary().path("categories");
        ApiResult main = DashboardApi.mainCategories(ctx.api, ctx.adminToken());
        ApiResult sub = DashboardApi.subCategories(ctx.api, ctx.adminToken());

        assertEquals(main.data().size(), categories.path("mainCategories").asInt(), "mainCategories. " + body());
        assertEquals(sub.data().size(), categories.path("subCategories").asInt(), "subCategories. " + body());
    }

    @Then("the dashboard plant counts should match the plant list, with low stock meaning quantity below 5")
    public void plantCounts() {
        JsonNode plants = summary().path("plants");
        int total = 0;
        int lowStock = 0;

        int page = 1;
        int totalPages;
        do {
            ApiResult result = DashboardApi.plants(ctx.api, ctx.adminToken(), page, PAGE_SIZE);
            assertEquals(200, result.status(), "Response body: " + result.body());
            for (JsonNode plant : result.data().path("content")) {
                total++;
                if (plant.path("quantity").asInt() < LOW_STOCK_BELOW) {
                    lowStock++;
                }
            }
            totalPages = result.data().path("totalPages").asInt();
            page++;
        } while (page <= totalPages);

        assertEquals(total, plants.path("total").asInt(), "plants.total. " + body());
        assertEquals(lowStock, plants.path("lowStock").asInt(), "plants.lowStock. " + body());
    }

    @Then("the dashboard sales count and revenue should match the sales list")
    public void salesCounts() {
        JsonNode sales = summary().path("sales");
        int count = 0;
        BigDecimal revenue = BigDecimal.ZERO;

        int page = 1;
        int totalPages;
        do {
            ApiResult result = DashboardApi.sales(ctx.api, ctx.adminToken(), page, PAGE_SIZE);
            assertEquals(200, result.status(), "Response body: " + result.body());
            for (JsonNode sale : result.data().path("content")) {
                count++;
                revenue = revenue.add(sale.path("totalPrice").decimalValue());
            }
            totalPages = result.data().path("totalPages").asInt();
            page++;
        } while (page <= totalPages);

        assertEquals(count, sales.path("total").asInt(), "sales.total. " + body());
        BigDecimal shown = sales.path("revenue").decimalValue();
        assertEquals(0, revenue.compareTo(shown),
                "sales.revenue should be " + revenue + " but was " + shown + ". " + body());
    }

    @Then("the dashboard user counts should match the users list")
    public void userCounts() {
        JsonNode users = summary().path("users");

        assertEquals(countUsers(null), users.path("total").asInt(), "users.total. " + body());
        assertEquals(countUsers("ACTIVE"), users.path("active").asInt(), "users.active. " + body());
        assertEquals(countUsers("INACTIVE"), users.path("inactive").asInt(), "users.inactive. " + body());
    }

    /** totalElements of a one-row page is the number of matching users. */
    private int countUsers(String status) {
        Map<String, String> query = status == null
                ? Map.of("size", "1")
                : Map.of("size", "1", "status", status);
        ApiResult result = UsersApi.list(ctx.api, ctx.adminToken(), query);
        assertEquals(200, result.status(), "Response body: " + result.body());
        return result.data().path("totalElements").asInt();
    }

    private JsonNode summary() {
        return ctx.lastResponse().data();
    }

    private String body() {
        return "Response body: " + ctx.lastResponse().body();
    }
}
