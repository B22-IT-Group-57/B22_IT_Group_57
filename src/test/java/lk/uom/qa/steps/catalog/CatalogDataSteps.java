package lk.uom.qa.steps.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Given;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.catalog.CatalogData;
import lk.uom.qa.support.catalog.CatalogData.Category;
import lk.uom.qa.support.catalog.CatalogData.Plant;
import lk.uom.qa.support.common.UiSession;

import java.util.List;
import java.util.Map;

/** "Given" steps that prepare data for the catalog and purchase scenarios (API and UI). */
public class CatalogDataSteps {
    private static final double DEFAULT_PRICE = 12.50;

    private final TestContext ctx;
    private final CatalogData data;

    public CatalogDataSteps(TestContext ctx, CatalogData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @Given("a plant exists in the catalog")
    public void aPlantExists() {
        data.createPlant("Plant", 10, DEFAULT_PRICE);
    }

    @Given("a plant with stock {int} exists in the catalog")
    public void aPlantWithStock(int stock) {
        data.createPlant("Plant", stock, DEFAULT_PRICE);
    }

    @Given("a plant named {string} exists in the catalog")
    public void aPlantNamed(String label) {
        data.createPlant(label, 10, DEFAULT_PRICE);
    }

    /** Table columns: name (a short label, made unique), stock, price. */
    @Given("the following plants exist in the catalog:")
    public void theFollowingPlants(List<Map<String, String>> rows) {
        for (Map<String, String> row : rows) {
            data.createPlant(row.get("name"), Integer.parseInt(row.get("stock")),
                    Double.parseDouble(row.get("price")));
        }
    }

    /** Makes sure the catalog has more than one page; creates only the plants that are missing. */
    @Given("at least {int} plants exist in the catalog")
    public void atLeastPlants(int minimum) {
        int missing = minimum - data.catalogSize();
        for (int i = 0; i < missing; i++) {
            data.createPlant("Fill", 10, DEFAULT_PRICE);
        }
    }

    @Given("a main category with two sub-categories exists, each with one plant")
    public void mainWithTwoSubs() {
        Category main = data.createMainCategory();
        Category first = data.createSubCategory(main);
        Category second = data.createSubCategory(main);
        Plant a = data.createPlant("A", 10, DEFAULT_PRICE, main, first);
        Plant b = data.createPlant("B", 10, DEFAULT_PRICE, main, second);
        ctx.data.put("filterMain", main);
        ctx.data.put("filterPlants", List.of(a, b));
    }

    @Given("a plant exists in a different main category")
    public void plantInOtherMain() {
        Category main = data.createMainCategory();
        Category sub = data.createSubCategory(main);
        ctx.data.put("otherPlant", data.createPlant("Other", 10, DEFAULT_PRICE, main, sub));
    }

    @Given("a new client with no purchases is authenticated with the API")
    public void newClientApi() {
        ctx.clientToken = data.newClient().path("token").asText();
    }

    @Given("a new client with no purchases is logged in to the Client App")
    public void newClientUi() {
        JsonNode login = data.newClient();
        ctx.clientToken = login.path("token").asText();
        UiSession.client(ctx.page(), login);
    }

    @Given("the client has bought {int} of that plant")
    public void clientHasBought(int quantity) {
        data.buy(ctx.clientToken(), data.current(), quantity);
    }

    @Given("the admin lowers the stock of that plant to {int}")
    public void adminLowersStock(int stock) {
        data.setStock(data.current(), stock);
    }
}
