package lk.uom.qa.steps.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.catalog.CatalogApi;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.plant.PlantApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.common.Payloads;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatalogSteps {
    private final TestContext ctx;

    public CatalogSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("a plant exists in the catalog")
    public void aPlantExists() {
        // unique each run; plant names must be 3 to 25 characters
        String name = "M6 Plant " + System.currentTimeMillis() % 1_000_000;

        ObjectNode body = Payloads.load("catalog/plant.json");
        body.put("name", name);
        body.put("categoryId", anySubCategoryId());

        ApiResult created = PlantApi.createPlant(ctx.api, ctx.adminToken(), body);
        assertEquals(201, created.status(), "Response body: " + created.body());

        long id = created.data().path("id").asLong();
        ctx.data.put("plantName", name);
        ctx.cleanups.add(() -> {
            ApiResult deleted = PlantApi.deletePlant(ctx.api, ctx.adminToken(), id);
            if (deleted.status() != 200) {
                throw new IllegalStateException("Could not delete plant " + id + ": " + deleted.body());
            }
        });
    }

    @When("a guest searches the catalog for that plant")
    public void guestSearches() {
        ctx.lastResponse = CatalogApi.search(ctx.api, (String) ctx.data.get("plantName"));
    }

    @When("a guest searches the catalog with the plant name {string}")
    public void guestSearchesWith(String typed) {
        String name = (String) ctx.data.get("plantName");
        String text = switch (typed) {
            case "in upper case" -> name.toUpperCase();
            case "in lower case" -> name.toLowerCase();
            case "without its start" -> name.substring(3);   // drops "M6 "
            default -> throw new IllegalArgumentException("Unknown option: " + typed);
        };
        ctx.lastResponse = CatalogApi.search(ctx.api, text);
    }

    @Then("the search results should contain only that plant")
    public void onlyThatPlant() {
        JsonNode plants = ctx.lastResponse().data().path("content");
        assertEquals(1, plants.size(), "Response body: " + ctx.lastResponse().body());
        assertEquals(ctx.data.get("plantName"), plants.get(0).path("name").asText());
    }

    private long anySubCategoryId() {
        for (JsonNode main : CatalogApi.categories(ctx.api).data()) {
            for (JsonNode sub : main.path("subCategories")) {
                return sub.path("id").asLong();
            }
        }
        throw new IllegalStateException("The app has no sub-category to put a plant in");
    }
}