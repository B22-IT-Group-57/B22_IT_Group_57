package lk.uom.qa.steps.sales;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.plant.PlantApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.sales.SalesData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SalesDataSteps {
    private final TestContext ctx;
    private final SalesData data;

    public SalesDataSteps(TestContext ctx, SalesData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @Given("a plant priced at {string} with stock {int} is available for sale")
    public void plantForSale(String price, int stock) {
        data.plant = data.createPlant(price, stock);
    }

    @Given("a plant that is out of stock exists")
    public void outOfStockPlant() {
        data.plant = data.createPlant("30.00", 0);
    }

    @Given("another plant is out of stock")
    public void anotherOutOfStockPlant() {
        data.otherPlant = data.createPlant("30.00", 0);
    }

    @Given("the admin has sold {int} of that plant")
    public void adminHasSold(int quantity) {
        data.sellAsAdmin(data.plant, quantity);
    }

    @Given("the admin has sold another plant")
    public void adminHasSoldAnotherPlant() {
        data.otherPlant = data.createPlant("30.00", 5);
        data.sellAsAdmin(data.otherPlant, 1);
    }

    @Given("the client has purchased {int} of that plant")
    public void clientHasBought(int quantity) {
        data.buyAsClient(data.plant, quantity);
    }

    @Given("the number of recorded sales is known")
    public void rememberSalesCount() {
        data.recordedSales = data.countAllSales();
    }

    @Then("the number of recorded sales should not change")
    public void salesCountUnchanged() {
        assertEquals(data.recordedSales, data.countAllSales());
    }

    @Then("no sale should be recorded for that plant")
    public void noSaleRecorded() {
        List<JsonNode> sales = data.salesOf(data.plant);
        assertEquals(0, sales.size(), "Sales found: " + sales);
    }

    @Then("the remaining stock of that plant should be {int}")
    public void stockShouldBe(int expected) {
        ApiResult plant = PlantApi.getPlant(ctx.api, ctx.adminToken(), data.plant.id());
        assertEquals(200, plant.status(), "Response body: " + plant.body());
        assertEquals(expected, plant.data().path("quantity").asInt(-1), "Response body: " + plant.body());
    }
}
