package lk.uom.qa.steps.sales;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.plant.PlantApi;
import lk.uom.qa.api.sales.SalesApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.sales.SalesData;
import lk.uom.qa.support.sales.TestPlant;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SalesSteps {
    private static final long UNKNOWN_SALE_ID = 999_999_999L;   // far above any real sale ID

    private final TestContext ctx;
    private final SalesData data;

    public SalesSteps(TestContext ctx, SalesData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @When("the admin requests the sales list")
    public void adminRequestsSales() {
        ctx.lastResponse = SalesApi.listSales(ctx.api, ctx.adminToken(), null);
    }

    @When("the sales list is requested without a token")
    public void salesRequestedWithoutToken() {
        ctx.lastResponse = SalesApi.listSales(ctx.api, null, null);
    }

    @When("the client requests the admin sales list")
    public void clientRequestsSales() {
        ctx.lastResponse = SalesApi.listSales(ctx.api, ctx.clientToken(), null);
    }

    @When("the admin requests the sales sold from {string} to {string}")
    public void adminRequestsSalesBetween(String from, String to) {
        ctx.lastResponse = SalesApi.listSales(ctx.api, ctx.adminToken(),
                Map.of("soldFrom", from, "soldTo", to));
    }

    @When("the admin requests the sales list for customer type {string}")
    public void adminRequestsSalesByCustomerType(String type) {
        ctx.lastResponse = SalesApi.listSales(ctx.api, ctx.adminToken(), Map.of("customerType", type));
    }

    @Then("the sales list should have at most {int} sales, newest first")
    public void newestFirst(int max) {
        List<Instant> dates = new ArrayList<>();
        returnedSales().forEach(sale -> dates.add(Instant.parse(sale.path("soldDate").asText())));

        assertTrue(dates.size() <= max, "Sales returned: " + dates.size());
        assertEquals(dates.stream().sorted((a, b) -> b.compareTo(a)).toList(), dates);
        assertEquals(data.saleId(data.plant, "ADMIN"), returnedSales().get(0).path("id").asLong(),
                "The sale just made should be first. " + responseBody());
    }

    @Then("every sale in the list should have a plant name, quantity, total price, sold date and customer")
    public void everySaleHasAllFields() {
        for (JsonNode sale : returnedSales()) {
            for (String field : List.of("plantName", "quantity", "totalPrice", "soldDate", "customer")) {
                assertTrue(sale.hasNonNull(field), field + " is missing in " + sale);
            }
        }
    }

    @Then("every sale in the list should have customer {string} and customer type {string}")
    public void everySaleHasCustomer(String customer, String type) {
        for (JsonNode sale : returnedSales()) {
            assertEquals(customer, sale.path("customer").asText(), "Sale: " + sale);
            assertEquals(type, sale.path("customerType").asText(), "Sale: " + sale);
        }
    }

    @Then("the sales list should include the admin sale but not the client purchase")
    public void includesOnlyAdminSale() {
        List<Long> ids = returnedSales().stream().map(sale -> sale.path("id").asLong()).toList();
        assertTrue(ids.contains(data.saleId(data.plant, "ADMIN")), responseBody());
        assertFalse(ids.contains(data.saleId(data.plant, "CLIENT")), responseBody());
    }

    @Then("no sales data should be returned")
    public void noSalesData() {
        assertFalse(ctx.lastResponse().body().hasNonNull("data"), responseBody());
    }

    @When("the admin sells {int} of that plant through the API")
    public void adminSells(int quantity) {
        ctx.lastResponse = SalesApi.sell(ctx.api, ctx.adminToken(), SalesData.saleBody(data.plant, quantity));
    }

    @When("the admin sends a sale request with quantity {int} and no plant")
    public void adminSellsWithoutPlant(int quantity) {
        ctx.lastResponse = SalesApi.sell(ctx.api, ctx.adminToken(), Map.of("quantity", quantity));
    }

    @When("the admin sends a sale request for that plant with quantity {int} and quantity {int} in the same body")
    public void adminSendsQuantityTwice(int first, int second) {
        // written as text, because a Map cannot hold the same field twice
        String body = """
                {"plantId": %d, "quantity": %d, "quantity": %d}""".formatted(data.plant.id(), first, second);
        ctx.lastResponse = SalesApi.sell(ctx.api, ctx.adminToken(), body);
    }

    @Then("the sale should show quantity {int}, total price {string} and customer {string}")
    public void saleShows(int quantity, String total, String customer) {
        JsonNode sale = ctx.lastResponse().data();
        assertEquals(data.plant.id(), sale.path("plantId").asLong(), responseBody());
        assertEquals(data.plant.name(), sale.path("plantName").asText(), responseBody());
        assertEquals(quantity, sale.path("quantity").asInt(), responseBody());
        assertEquals(0, new BigDecimal(total).compareTo(sale.path("totalPrice").decimalValue()), responseBody());
        assertEquals(customer, sale.path("customer").asText(), responseBody());
    }

    @When("the admin deletes that sale through the API")
    public void adminDeletesSale() {
        ctx.lastResponse = SalesApi.deleteSale(ctx.api, ctx.adminToken(), data.saleId(data.plant, "ADMIN"));
    }

    @When("the admin deletes a sale that does not exist")
    public void adminDeletesUnknownSale() {
        ctx.lastResponse = SalesApi.deleteSale(ctx.api, ctx.adminToken(), UNKNOWN_SALE_ID);
    }

    @When("the admin requests the in-stock plant list")
    public void adminRequestsInStockPlants() {
        ctx.lastResponse = SalesApi.inStockPlants(ctx.api, ctx.adminToken());
    }

    @Then("the in-stock list should show that plant with stock {int}")
    public void inStockListShows(int stock) {
        JsonNode plant = findById(ctx.lastResponse(), data.plant);
        assertEquals(stock, plant.path("quantity").asInt(), responseBody());
        assertEquals(data.plant.name() + " (Stock: " + stock + ")", plant.path("label").asText());
    }

    @Then("the in-stock list should not include the out-of-stock plant")
    public void inStockListExcludesOther() {
        assertTrue(findById(ctx.lastResponse(), data.otherPlant).isMissingNode(), responseBody());
        for (JsonNode plant : ctx.lastResponse().data()) {
            assertTrue(plant.path("quantity").asInt() > 0, "Out of stock but listed: " + plant);
        }
    }

    @Then("the in-stock list should be sorted by plant name")
    public void inStockListSorted() {
        List<String> names = new ArrayList<>();
        ctx.lastResponse().data().forEach(plant -> names.add(plant.path("name").asText()));
        assertEquals(names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), names);
    }

    @Then("every label in the in-stock list should show the plant name and its stock")
    public void inStockLabels() {
        for (JsonNode plant : ctx.lastResponse().data()) {
            assertEquals(plant.path("name").asText() + " (Stock: " + plant.path("quantity").asInt() + ")",
                    plant.path("label").asText());
        }
    }

    @Then("that plant should not be in the in-stock plant list")
    public void plantNotInStockList() {
        ApiResult inStock = SalesApi.inStockPlants(ctx.api, ctx.adminToken());
        assertEquals(200, inStock.status(), "Response body: " + inStock.body());
        assertTrue(findById(inStock, data.plant).isMissingNode(), "Response body: " + inStock.body());
    }

    @When("the admin deletes that plant through the API")
    public void adminDeletesPlant() {
        ctx.lastResponse = PlantApi.deletePlant(ctx.api, ctx.adminToken(), data.plant.id());
    }

    @Then("that plant should still exist")
    public void plantStillExists() {
        ApiResult plant = PlantApi.getPlant(ctx.api, ctx.adminToken(), data.plant.id());
        assertEquals(200, plant.status(), "Response body: " + plant.body());
        assertEquals(data.plant.name(), plant.data().path("name").asText());
    }

    @Then("that plant should no longer exist")
    public void plantNoLongerExists() {
        ApiResult plant = PlantApi.getPlant(ctx.api, ctx.adminToken(), data.plant.id());
        assertEquals(404, plant.status(), "Response body: " + plant.body());
        assertEquals("Plant not found", plant.message());
    }

    // The sales in the last reply. Fails when the list is empty, so a check on "every sale" can't pass on nothing
    private List<JsonNode> returnedSales() {
        List<JsonNode> sales = new ArrayList<>();
        ctx.lastResponse().data().path("content").forEach(sales::add);
        assertFalse(sales.isEmpty(), "No sales returned. " + responseBody());
        return sales;
    }

    private static JsonNode findById(ApiResult result, TestPlant wanted) {
        for (JsonNode plant : result.data()) {
            if (plant.path("id").asLong() == wanted.id()) {
                return plant;
            }
        }
        return result.data().path("not found");   // a "missing" node
    }

    private String responseBody() {
        return "Response body: " + ctx.lastResponse().body();
    }
}
