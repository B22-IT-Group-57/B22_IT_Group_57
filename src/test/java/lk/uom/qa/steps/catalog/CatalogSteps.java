package lk.uom.qa.steps.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.catalog.CatalogApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.catalog.CatalogData;
import lk.uom.qa.support.catalog.CatalogData.Category;
import lk.uom.qa.support.catalog.CatalogData.Plant;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plant Catalog API steps (Member 6): list, filter, sort, search and plant details. */
public class CatalogSteps {
    private static final long MISSING_PLANT_ID = 999_999_999L;

    private final TestContext ctx;
    private final CatalogData data;

    public CatalogSteps(TestContext ctx, CatalogData data) {
        this.ctx = ctx;
        this.data = data;
    }

    // ---------- When ----------

    @When("a guest searches the catalog for that plant")
    public void guestSearches() {
        ctx.lastResponse = CatalogApi.search(ctx.api, data.current().name());
    }

    @When("a guest searches the catalog with the plant name {string}")
    public void guestSearchesWith(String typed) {
        String name = data.current().name();
        String text = switch (typed) {
            case "in upper case" -> name.toUpperCase();
            case "in lower case" -> name.toLowerCase();
            case "without its start" -> name.substring(3);   // drops "M6 "
            default -> throw new IllegalArgumentException("Unknown option: " + typed);
        };
        ctx.lastResponse = CatalogApi.search(ctx.api, text);
    }

    @When("a guest searches the catalog for {string}")
    public void guestSearchesFor(String text) {
        ctx.lastResponse = CatalogApi.search(ctx.api, text);
    }

    @When("a guest opens the plant catalog without any options")
    public void guestOpensCatalog() {
        ctx.lastResponse = CatalogApi.plants(ctx.api, Map.of());
    }

    @When("a guest opens page {string} of the plant catalog")
    public void guestOpensPage(String page) {
        ctx.lastResponse = CatalogApi.plants(ctx.api, Map.of("page", page));
    }

    @When("a guest filters the catalog by that main category")
    public void guestFilters() {
        Category main = (Category) ctx.data.get("filterMain");
        ctx.lastResponse = CatalogApi.plants(ctx.api, Map.of("categoryId", String.valueOf(main.id())));
    }

    @When("a guest sorts the catalog by {string} in {string} order with {int} per page")
    public void guestSorts(String sortBy, String sortDir, int size) {
        ctx.lastResponse = CatalogApi.plants(ctx.api,
                Map.of("sortBy", sortBy, "sortDir", sortDir, "size", String.valueOf(size)));
    }

    @When("a guest opens the details of that plant")
    public void guestOpensDetails() {
        ctx.lastResponse = CatalogApi.plantById(ctx.api, data.current().id());
    }

    @When("a guest opens the details of a plant that does not exist")
    public void guestOpensMissingPlant() {
        ctx.lastResponse = CatalogApi.plantById(ctx.api, MISSING_PLANT_ID);
    }

    // ---------- Then: lists ----------

    @Then("the search results should contain only that plant")
    public void onlyThatPlant() {
        JsonNode plants = content();
        assertEquals(1, plants.size(), body());
        assertEquals(data.current().name(), plants.get(0).path("name").asText(), body());
    }

    @Then("the catalog should show page 1 with 12 plants and more pages after it")
    public void defaultPaging() {
        JsonNode page = ctx.lastResponse().data();
        int total = page.path("totalElements").asInt();
        assertEquals(1, page.path("page").asInt(), "page. " + body());
        assertEquals(12, page.path("size").asInt(), "size. " + body());
        assertEquals(12, page.path("content").size(), "plants on page 1. " + body());
        assertEquals((total + 11) / 12, page.path("totalPages").asInt(), "totalPages. " + body());
        assertTrue(page.path("totalPages").asInt() > 1, "there should be more than one page. " + body());
        assertTrue(page.path("first").asBoolean(), "first. " + body());
        assertFalse(page.path("last").asBoolean(), "last. " + body());
    }

    @Then("the catalog plants should be sorted by name from A to Z")
    public void sortedByName() {
        // the database sorts letters without caring about case or accents
        Collator collator = Collator.getInstance(Locale.ENGLISH);
        collator.setStrength(Collator.PRIMARY);
        List<String> names = names();
        for (int i = 1; i < names.size(); i++) {
            assertTrue(collator.compare(names.get(i - 1), names.get(i)) <= 0,
                    "\"" + names.get(i - 1) + "\" should come before \"" + names.get(i) + "\". Names: " + names);
        }
    }

    @Then("every catalog plant should show its category path, price and stock details")
    public void everyPlantHasDetails() {
        for (JsonNode plant : content()) {
            String which = "Plant " + plant + ": ";
            assertTrue(plant.path("id").asLong() > 0, which + "id");
            assertFalse(plant.path("name").asText().isBlank(), which + "name");
            assertTrue(plant.path("categoryPath").asText().contains(" > "), which + "categoryPath");
            assertTrue(plant.path("price").asDouble() > 0, which + "price");
            assertStockRules(plant, which);
        }
    }

    @Then("the catalog should contain exactly the plants of that main category's sub-categories")
    public void onlyPlantsOfMain() {
        Category main = (Category) ctx.data.get("filterMain");
        @SuppressWarnings("unchecked")
        List<Plant> expected = (List<Plant>) ctx.data.get("filterPlants");
        Plant other = (Plant) ctx.data.get("otherPlant");

        assertEquals(expected.size(), ctx.lastResponse().data().path("totalElements").asInt(), body());
        Set<String> expectedNames = new HashSet<>();
        expected.forEach(p -> expectedNames.add(p.name()));
        assertEquals(expectedNames, new HashSet<>(names()), body());
        for (JsonNode plant : content()) {
            assertTrue(plant.path("categoryPath").asText().startsWith(main.name() + " > "),
                    "categoryPath of " + plant.path("name").asText() + ". " + body());
        }
        assertFalse(names().contains(other.name()), "plant from another main category was returned. " + body());
    }

    @Then("the catalog prices should go from highest to lowest")
    public void pricesDescending() {
        JsonNode plants = content();
        assertTrue(ctx.lastResponse().data().path("totalElements").asInt() <= plants.size(),
                "more plants than fit on one page; the check would miss some. " + body());
        for (int i = 1; i < plants.size(); i++) {
            double before = plants.get(i - 1).path("price").asDouble();
            double now = plants.get(i).path("price").asDouble();
            assertTrue(before >= now, "price " + before + " should not come before " + now + ". " + body());
        }
    }

    @Then("the plants priced {double} should be in ascending ID order")
    public void tiesById(double price) {
        List<Long> ids = new ArrayList<>();
        for (JsonNode plant : content()) {
            if (Math.abs(plant.path("price").asDouble() - price) < 0.001) {
                ids.add(plant.path("id").asLong());
            }
        }
        long mine = data.createdPlants().stream().filter(p -> Math.abs(p.price() - price) < 0.001).count();
        assertTrue(ids.size() >= mine, "all plants priced " + price + " should be listed. IDs: " + ids);
        for (int i = 1; i < ids.size(); i++) {
            assertTrue(ids.get(i - 1) < ids.get(i), "plants with equal price should be in ID order: " + ids);
        }
    }

    @Then("the catalog page should be empty")
    public void pageEmpty() {
        assertEquals(0, content().size(), body());
    }

    @Then("every plant found should have {string} in its name")
    public void everyNameContains(String text) {
        List<String> names = names();
        assertTrue(names.contains(data.current().name()), "the plant with \"" + text + "\" should be found: " + names);
        for (String name : names) {
            assertTrue(name.toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT)),
                    "\"" + name + "\" does not contain \"" + text + "\". Names: " + names);
        }
    }

    // ---------- Then: plant details ----------

    @Then("the plant details should show the plant's name, category path and price")
    public void detailsShowNamePathAndPrice() {
        Plant expected = data.current();
        JsonNode plant = ctx.lastResponse().data();
        assertEquals(expected.id(), plant.path("id").asLong(), body());
        assertEquals(expected.name(), plant.path("name").asText(), body());
        assertEquals(expected.categoryPath(), plant.path("categoryPath").asText(), body());
        assertEquals(expected.price(), plant.path("price").asDouble(), 0.001, body());
    }

    @Then("the plant stock should show status {string} and label {string}, and the plant can be bought")
    public void stockShows(String status, String label) {
        JsonNode plant = ctx.lastResponse().data();
        assertEquals(status, plant.path("stockStatus").asText(), body());
        assertEquals(label, plant.path("stockLabel").asText(), body());
        assertTrue(plant.path("canBuy").asBoolean(), "canBuy should be true. " + body());
    }

    @Then("the available quantity should be {int}")
    public void availableQuantityIs(int expected) {
        assertEquals(expected, ctx.lastResponse().data().path("availableQuantity").asInt(), body());
    }

    @Then("the available quantity should be hidden")
    public void availableQuantityIsHidden() {
        JsonNode quantity = ctx.lastResponse().data().path("availableQuantity");
        assertTrue(quantity.isNull() || quantity.isMissingNode(),
                "availableQuantity should be hidden (null). " + body());
    }

    // ---------- helpers ----------

    /** SRS 7.3 stock display rules, checked against what the API says about one plant. */
    private static void assertStockRules(JsonNode plant, String which) {
        String status = plant.path("stockStatus").asText();
        JsonNode quantity = plant.path("availableQuantity");
        switch (status) {
            case "OUT_OF_STOCK" -> {
                assertEquals("Out of Stock", plant.path("stockLabel").asText(), which + "stockLabel");
                assertFalse(plant.path("canBuy").asBoolean(), which + "canBuy");
                assertTrue(quantity.isNull(), which + "availableQuantity");
            }
            case "LOW_STOCK" -> {
                int left = quantity.asInt();
                assertTrue(left >= 1 && left <= 4, which + "availableQuantity 1 to 4");
                assertEquals("Only " + left + " left", plant.path("stockLabel").asText(), which + "stockLabel");
                assertTrue(plant.path("canBuy").asBoolean(), which + "canBuy");
            }
            case "IN_STOCK" -> {
                assertEquals("In Stock", plant.path("stockLabel").asText(), which + "stockLabel");
                assertTrue(plant.path("canBuy").asBoolean(), which + "canBuy");
                assertTrue(quantity.isNull(), which + "availableQuantity");
            }
            default -> throw new AssertionError(which + "unknown stockStatus " + status);
        }
    }

    private JsonNode content() {
        return ctx.lastResponse().data().path("content");
    }

    private List<String> names() {
        List<String> names = new ArrayList<>();
        content().forEach(p -> names.add(p.path("name").asText()));
        return names;
    }

    private String body() {
        return "Response body: " + ctx.lastResponse().body();
    }
}
