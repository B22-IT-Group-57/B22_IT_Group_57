package lk.uom.qa.steps.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.catalog.CatalogSetupApi;
import lk.uom.qa.api.catalog.PurchaseApi;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.catalog.CatalogData;
import lk.uom.qa.support.catalog.CatalogData.Plant;
import lk.uom.qa.support.common.Payloads;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Buy Plant and My Purchases API steps (Member 6). */
public class PurchaseSteps {
    private final TestContext ctx;
    private final CatalogData data;

    public PurchaseSteps(TestContext ctx, CatalogData data) {
        this.ctx = ctx;
        this.data = data;
    }

    // ---------- When ----------

    @When("the client opens the buy details of that plant")
    public void clientBuyInfo() {
        ctx.lastResponse = PurchaseApi.buyInfo(ctx.api, ctx.clientToken(), data.current().id());
    }

    @When("the admin opens the buy details of that plant")
    public void adminBuyInfo() {
        ctx.lastResponse = PurchaseApi.buyInfo(ctx.api, data.adminToken(), data.current().id());
    }

    @When("the client buys {int} of that plant")
    public void clientBuys(int quantity) {
        ObjectNode body = Payloads.load("catalog/purchase.json");
        body.put("plantId", data.current().id());
        body.put("quantity", quantity);
        ctx.lastResponse = PurchaseApi.purchase(ctx.api, ctx.clientToken(), body);
        if (ctx.lastResponse.status() == 201) {
            data.rememberPurchase(ctx.lastResponse.data());
        }
    }

    /** The quantity is written into the JSON exactly as given, so huge numbers stay huge. */
    @When("the client buys that plant with the quantity {string}")
    public void clientBuysRaw(String quantity) {
        String body = "{\"plantId\":" + data.current().id() + ",\"quantity\":" + quantity + "}";
        ctx.lastResponse = PurchaseApi.purchase(ctx.api, ctx.clientToken(), body);
    }

    @When("{int} purchases of {int} item of that plant are sent at the same time")
    public void parallelPurchases(int times, int quantity) {
        String body = "{\"plantId\":" + data.current().id() + ",\"quantity\":" + quantity + "}";
        ctx.data.put("parallelResults",
                PurchaseApi.purchaseAtTheSameTime(Config.baseUrl(), ctx.clientToken(), body, times));
    }

    @When("the client opens their purchase list")
    public void clientPurchases() {
        ctx.lastResponse = PurchaseApi.myPurchases(ctx.api, ctx.clientToken(), Map.of());
    }

    @When("the admin deletes the sale of that purchase")
    public void adminDeletesSale() {
        long saleId = saleOfLastPurchase().path("id").asLong();
        ctx.data.put("deletedSaleId", saleId);
        ctx.lastResponse = CatalogSetupApi.deleteSale(ctx.api, data.adminToken(), saleId);
    }

    @When("the admin deletes the same sale again")
    public void adminDeletesSaleAgain() {
        long saleId = (Long) ctx.data.get("deletedSaleId");
        ctx.lastResponse = CatalogSetupApi.deleteSale(ctx.api, data.adminToken(), saleId);
    }

    // ---------- Then ----------

    @Then("the buy details should show the plant's name, price and an available stock of {int}")
    public void buyInfoShows(int stock) {
        Plant plant = data.current();
        JsonNode info = ctx.lastResponse().data();
        assertEquals(plant.id(), info.path("plantId").asLong(), body());
        assertEquals(plant.name(), info.path("plantName").asText(), body());
        assertEquals(plant.price(), info.path("unitPrice").asDouble(), 0.001, body());
        assertEquals(stock, info.path("availableStock").asInt(), body());
        assertFalse(info.path("outOfStock").asBoolean(), "outOfStock should be false. " + body());
    }

    @Then("the purchase should show {int} items of that plant with the correct total price")
    public void purchaseShows(int quantity) {
        Plant plant = data.current();
        JsonNode purchase = ctx.lastResponse().data();
        assertTrue(purchase.path("id").asLong() > 0, "purchase id. " + body());
        assertEquals(plant.id(), purchase.path("plantId").asLong(), body());
        assertEquals(plant.name(), purchase.path("plantName").asText(), body());
        assertEquals(quantity, purchase.path("quantity").asInt(), body());
        assertEquals(plant.price(), purchase.path("unitPrice").asDouble(), 0.001, body());
        assertEquals(plant.price() * quantity, purchase.path("totalPrice").asDouble(), 0.001, body());
        assertFalse(purchase.path("purchaseDate").asText().isBlank(), "purchaseDate. " + body());
    }

    @Then("the admin should see a sale of {int} items of that plant for the client")
    public void adminSeesSale(int quantity) {
        JsonNode sale = saleOfLastPurchase();
        assertEquals(quantity, sale.path("quantity").asInt(), "sale: " + sale);
        assertEquals(data.current().id(), sale.path("plantId").asLong(), "sale: " + sale);
        assertEquals("CLIENT", sale.path("customerType").asText(), "sale: " + sale);
    }

    @Then("the stock of that plant should be {int}")
    public void stockIs(int expected) {
        assertEquals(expected, data.stockOf(data.current()), "stock of " + data.current().name());
    }

    @Then("the purchase error for quantity should be shown")
    public void quantityErrorShown() {
        String error = ctx.lastResponse().error("quantity");
        assertTrue(error != null && !error.isBlank(), "a quantity error should be returned. " + body());
    }

    @Then("exactly {int} purchase should succeed and the other {int} should fail with status {int}")
    public void parallelOutcome(int succeeded, int failed, int failStatus) {
        @SuppressWarnings("unchecked")
        List<ApiResult> results = (List<ApiResult>) ctx.data.get("parallelResults");
        List<Integer> statuses = new ArrayList<>();
        results.forEach(r -> statuses.add(r.status()));
        long ok = statuses.stream().filter(s -> s == 201).count();
        long refused = statuses.stream().filter(s -> s == failStatus).count();
        assertEquals(succeeded, ok, "successful purchases. Statuses: " + statuses);
        assertEquals(failed, refused, "refused purchases. Statuses: " + statuses);
    }

    @Then("the purchases should be listed newest first with dates in UTC")
    public void newestFirstInUtc() {
        JsonNode purchases = ctx.lastResponse().data().path("content");
        assertTrue(purchases.size() > 0, "the list should not be empty. " + body());
        assertEquals(data.lastPurchase().path("id").asLong(), purchases.get(0).path("id").asLong(),
                "the latest purchase should be first. " + body());
        Instant before = null;
        for (JsonNode purchase : purchases) {
            String date = purchase.path("purchaseDate").asText();
            assertTrue(date.endsWith("Z"), "date should be in UTC (end with Z): " + date);
            Instant now = Instant.parse(date);
            if (before != null) {
                assertFalse(now.isAfter(before), "purchases are not newest first. " + body());
            }
            before = now;
        }
    }

    @Then("the purchase list should be empty")
    public void listEmpty() {
        JsonNode page = ctx.lastResponse().data();
        assertEquals(0, page.path("totalElements").asInt(), "the new client should have no purchases. " + body());
        assertEquals(0, page.path("content").size(), body());
    }

    @Then("that purchase should not be in the purchase list")
    public void purchaseNotListed() {
        long id = data.lastPurchase().path("id").asLong();
        for (JsonNode purchase : ctx.lastResponse().data().path("content")) {
            assertFalse(purchase.path("id").asLong() == id, "deleted purchase " + id + " is still listed. " + body());
        }
    }

    // ---------- helpers ----------

    /** The admin's sale record for the latest purchase (sales are listed newest first). */
    private JsonNode saleOfLastPurchase() {
        long purchaseId = data.lastPurchase().path("id").asLong();
        ApiResult sales = CatalogSetupApi.sales(ctx.api, data.adminToken(), Map.of("size", "50"));
        for (JsonNode sale : sales.data().path("content")) {
            if (sale.path("id").asLong() == purchaseId) {
                return sale;
            }
        }
        throw new AssertionError("No sale found for purchase " + purchaseId + ". Sales: " + sales.body());
    }

    private String body() {
        return "Response body: " + ctx.lastResponse().body();
    }
}
