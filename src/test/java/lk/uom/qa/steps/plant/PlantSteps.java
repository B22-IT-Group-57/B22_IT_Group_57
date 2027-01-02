package lk.uom.qa.steps.plant;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.plant.PlantApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.category.CategoryData;
import lk.uom.qa.support.category.CategoryData.Category;
import lk.uom.qa.support.plant.PlantData;
import lk.uom.qa.support.plant.PlantData.Plant;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Admin Plants API steps (Member 2). */
public class PlantSteps {
    private static final long MISSING_PLANT_ID = 999_999_999L;

    private final TestContext ctx;
    private final PlantData data;
    private final CategoryData categories;
    private ObjectNode sent;                 // the body of the latest create or update request
    private BigDecimal priceBefore;
    private Category filterMain;
    private final List<String> plantsOfMain = new ArrayList<>();        // in name order
    private final List<String> sortedSubCategories = new ArrayList<>(); // by parent name, then name
    private final List<Long> shownIds = new ArrayList<>();

    public PlantSteps(TestContext ctx, PlantData data, CategoryData categories) {
        this.ctx = ctx;
        this.data = data;
        this.categories = categories;
    }

    // ---------- Given ----------

    @Given("an admin plant exists")
    public void plantExists() {
        priceBefore = data.saved(data.createPlant(PlantData.unique("Plant"))).path("price").decimalValue();
    }

    @Given("at least {int} plants exist in the admin plant list")
    public void atLeastPlants(int minimum) {
        int missing = minimum - data.countAll();
        for (int i = 0; i < missing; i++) {
            data.createPlant(PlantData.unique("Plant"));
        }
    }

    @Given("one plant with the letter {string} and one with the letter {string} exist")
    public void accentedAndPlain(String accented, String plain) {
        data.createPlant(PlantData.unique("Caf" + plain));
        data.createPlant(PlantData.unique("Caf" + accented));   // "that plant"
    }

    @Given("a main category has two sub-categories, each with one admin plant")
    public void mainWithTwoSubs() {
        filterMain = data.mainCategory();
        Category otherSub = categories.createSub(filterMain, CategoryData.unique("M2S"));
        // created out of name order, so the default sort is really checked
        Plant second = data.createPlant(PlantData.unique("Palm"));
        Plant first = data.createPlant(PlantData.unique("Fern"), otherSub);
        plantsOfMain.addAll(List.of(first.name(), second.name()));
    }

    @Given("an admin plant exists in a different main category")
    public void plantInOtherMain() {
        Category main = categories.createMain(CategoryData.unique("M2"));
        data.createPlant(PlantData.unique("Other"), categories.createSub(main, CategoryData.unique("M2S")));
    }

    @Given("two main categories with sub-categories exist, created out of name order")
    public void twoMainsWithSubs() {
        Category lastMain = categories.createMain(CategoryData.unique("M2O"));
        Category firstMain = categories.createMain(CategoryData.unique("M2G"));
        Category third = categories.createSub(lastMain, CategoryData.unique("M2A"));
        Category second = categories.createSub(firstMain, CategoryData.unique("M2R"));
        Category first = categories.createSub(firstMain, CategoryData.unique("M2H"));
        sortedSubCategories.addAll(List.of(first.name(), second.name(), third.name()));
    }

    // ---------- When ----------

    @When("the admin creates a plant with price {string} and quantity {int}")
    public void createWith(String price, int quantity) {
        ObjectNode body = newBody();
        body.put("price", new BigDecimal(price));
        body.put("quantity", quantity);
        create(ctx.adminToken(), body);
    }

    @When("the admin creates a plant with a name of {int} characters and quantity {int}")
    public void createWithNameLength(int length, int quantity) {
        ObjectNode body = data.body(CategoryData.randomLetters(length));
        body.put("quantity", quantity);
        create(ctx.adminToken(), body);
    }

    @When("the admin creates a plant in a main category")
    public void createInMainCategory() {
        create(ctx.adminToken(), data.body(PlantData.unique("New"), data.mainCategory()));
    }

    @When("the admin creates a plant with the same name in upper case")
    public void createDuplicate() {
        create(ctx.adminToken(), data.body(data.current().name().toUpperCase()));
    }

    @When("a plant is sent without a token")
    public void createWithoutToken() {
        create(null, newBody());
    }

    @When("the admin creates a plant with the price text {string}")
    public void createWithPriceText(String price) {
        ObjectNode body = newBody();
        body.put("price", price);
        create(ctx.adminToken(), body);
    }

    @When("the admin creates a plant with quantity {long}")
    public void createWithQuantity(long quantity) {
        ObjectNode body = newBody();
        body.put("quantity", quantity);
        create(ctx.adminToken(), body);
    }

    @When("the admin changes the price of that plant to {int}")
    public void changePrice(int price) {
        sent = data.body(data.current().name());
        sent.put("price", price);
        update();
    }

    @When("the admin changes that plant to a new name, price {string} and quantity {int}")
    public void changePlant(String price, int quantity) {
        sent = newBody();
        sent.put("price", new BigDecimal(price));
        sent.put("quantity", quantity);
        update();
    }

    @When("the admin requests the details of that plant")
    public void openPlant() {
        ctx.lastResponse = PlantApi.getPlant(ctx.api, ctx.adminToken(), data.current().id());
    }

    @When("the admin requests the details of a plant that does not exist")
    public void openMissingPlant() {
        ctx.lastResponse = PlantApi.getPlant(ctx.api, ctx.adminToken(), MISSING_PLANT_ID);
    }

    @When("the client requests the admin plant list")
    public void listAsClient() {
        ctx.lastResponse = PlantApi.listPlants(ctx.api, ctx.clientToken(), null);
    }

    @When("the admin filters the plant list by that main category")
    public void filterByMain() {
        list(Map.of("categoryId", String.valueOf(filterMain.id())));
    }

    @When("the admin requests the sub-category list")
    public void openSubCategories() {
        ctx.lastResponse = PlantApi.subCategories(ctx.api, ctx.adminToken());
    }

    @When("the admin opens page {string} of the plant list")
    public void openPage(String page) {
        list(Map.of("page", page));
    }

    @When("the admin searches the plant list for {string}")
    public void search(String text) {
        list(Map.of("search", text, "size", "100"));
    }

    @When("the admin opens pages 1 and 2 of the plant list with {int} plants per page")
    public void openTwoPages(int size) {
        for (int page = 1; page <= 2; page++) {
            list(Map.of("page", String.valueOf(page), "size", String.valueOf(size)));
            assertEquals(200, ctx.lastResponse().status(), body());
            shownIds.addAll(ids(ctx.lastResponse()));
        }
    }

    // ---------- Then ----------

    @Then("the new plant should be returned with the values that were sent")
    public void createdPlantReturned() {
        assertTrue(ctx.lastResponse().data().path("id").asLong() > 0, "id should be generated. " + body());
        assertSentValues();
    }

    @Then("the plant details should show the new values")
    public void newValuesShown() {
        assertEquals(data.current().id(), ctx.lastResponse().data().path("id").asLong(), body());
        assertSentValues();
    }

    @Then("the plant response should contain no data")
    public void noData() {
        assertTrue(ctx.lastResponse().data().isMissingNode(), "data should not be present. " + body());
    }

    @Then("only the plants of that main category's sub-categories should be listed, in name order")
    public void onlyPlantsOfMain() {
        List<String> names = new ArrayList<>();
        for (JsonNode plant : ctx.lastResponse().data().path("content")) {
            names.add(plant.path("name").asText());
            assertEquals(filterMain.name(), plant.path("parentCategoryName").asText(), body());
        }
        assertEquals(plantsOfMain, names, body());
    }

    @Then("the plant list should be page 1 with a page size of 10")
    public void defaultPaging() {
        JsonNode page = ctx.lastResponse().data();
        assertEquals(1, page.path("page").asInt(), "page. " + body());
        assertEquals(10, page.path("size").asInt(), "size. " + body());
    }

    @Then("the sub-category list should contain only sub-categories")
    public void onlySubCategories() {
        for (JsonNode category : ctx.lastResponse().data()) {
            assertTrue(category.path("parentId").asLong() > 0, "not a sub-category: " + category);
        }
    }

    @Then("the new sub-categories should be listed by parent name, then by name")
    public void subCategoriesInOrder() {
        // other people's sub-categories may also be listed, so only ours are compared
        List<String> ours = new ArrayList<>();
        for (JsonNode category : ctx.lastResponse().data()) {
            String name = category.path("name").asText();
            if (sortedSubCategories.contains(name)) {
                ours.add(name);
            }
        }
        assertEquals(sortedSubCategories, ours, body());
    }

    @Then("the plant response should include an error for {string}")
    public void hasFieldError(String field) {
        assertFalse(ctx.lastResponse().error(field).isBlank(), "no error for " + field + ". " + body());
    }

    @Then("no plant with the sent name should be saved")
    public void nothingSaved() {
        String name = sent.path("name").asText();
        assertFalse(data.plantExists(name), "\"" + name + "\" should not be saved");
    }

    @Then("the saved price of that plant should not change")
    public void priceUnchanged() {
        BigDecimal now = data.saved(data.current()).path("price").decimalValue();
        assertEquals(0, priceBefore.compareTo(now), "price before: " + priceBefore + ", now: " + now);
    }

    @Then("the plant list page should be empty")
    public void pageEmpty() {
        assertEquals(0, ctx.lastResponse().data().path("content").size(), body());
    }

    @Then("the two pages should show the first {int} plants with none missing")
    public void noneMissing(int count) {
        ApiResult all = PlantApi.listPlants(ctx.api, ctx.adminToken(), Map.of("size", String.valueOf(count)));
        assertEquals(200, all.status(), "Response body: " + all.body());
        List<Long> expected = ids(all);
        assertEquals(count, expected.size(), "plants on the single page");
        assertEquals(expected, shownIds, "plant IDs on pages 1 and 2");
    }

    @Then("only plants with {string} in the name should be found, including the new one")
    public void onlyNamesWith(String text) {
        List<String> names = new ArrayList<>();
        for (JsonNode plant : ctx.lastResponse().data().path("content")) {
            names.add(plant.path("name").asText());
        }
        assertTrue(names.contains(data.current().name()), "the new plant should be found: " + names);
        for (String name : names) {
            assertTrue(name.toLowerCase(Locale.ROOT).contains(text),
                    "\"" + name + "\" does not contain \"" + text + "\". Names: " + names);
        }
    }

    // ---------- helpers ----------

    private ObjectNode newBody() {
        return data.body(PlantData.unique("New"));
    }

    private void create(String token, ObjectNode body) {
        sent = body;
        ctx.lastResponse = PlantApi.createPlant(ctx.api, token, body);
        if (ctx.lastResponse.status() == 201) {
            // also when the app wrongly accepts it, so nothing is left behind
            data.deleteAfterScenario(ctx.lastResponse.data().path("id").asLong());
        }
    }

    private void update() {
        ctx.lastResponse = PlantApi.updatePlant(ctx.api, ctx.adminToken(), data.current().id(), sent);
    }

    private void assertSentValues() {
        JsonNode plant = ctx.lastResponse().data();
        int quantity = sent.path("quantity").asInt();
        assertEquals(sent.path("name").asText(), plant.path("name").asText(), body());
        assertEquals(sent.path("categoryId").asLong(), plant.path("categoryId").asLong(), body());
        assertEquals(data.subCategory().name(), plant.path("categoryName").asText(), body());
        assertEquals(data.mainCategory().name(), plant.path("parentCategoryName").asText(), body());
        assertEquals(0, sent.path("price").decimalValue().compareTo(plant.path("price").decimalValue()),
                "price. " + body());
        assertEquals(quantity, plant.path("quantity").asInt(), body());
        assertEquals(quantity < 5, plant.path("lowStock").asBoolean(), "lowStock. " + body());
    }

    private void list(Map<String, String> query) {
        ctx.lastResponse = PlantApi.listPlants(ctx.api, ctx.adminToken(), query);
    }

    private static List<Long> ids(ApiResult result) {
        List<Long> ids = new ArrayList<>();
        for (JsonNode plant : result.data().path("content")) {
            ids.add(plant.path("id").asLong());
        }
        return ids;
    }

    private String body() {
        return "Response body: " + ctx.lastResponse().body();
    }
}
