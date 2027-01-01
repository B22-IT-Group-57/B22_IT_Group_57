package lk.uom.qa.steps.category;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.category.CategoryApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.category.CategoryData;
import lk.uom.qa.support.category.CategoryData.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Admin Categories API steps (Member 1). */
public class CategorySteps {
    private static final long MISSING_CATEGORY_ID = 999_999_999L;

    private final TestContext ctx;
    private final CategoryData data;
    private String sentName;                 // the name in the latest create or update request
    private Category subCategory;
    private final List<String> sortedMainNames = new ArrayList<>();

    public CategorySteps(TestContext ctx, CategoryData data) {
        this.ctx = ctx;
        this.data = data;
    }

    // ---------- Given ----------

    @Given("a main category exists")
    public void mainCategoryExists() {
        data.createMain(CategoryData.unique("M1"));
    }

    @Given("a main category with {int} sub-categories exists")
    public void mainCategoryWithSubs(int count) {
        Category main = data.createMain(CategoryData.unique("M1"));
        for (int i = 0; i < count; i++) {
            data.createSub(main, CategoryData.unique("M1S"));
        }
    }

    @Given("at least {int} categories exist")
    public void atLeastCategories(int minimum) {
        int missing = minimum - data.countAll();
        for (int i = 0; i < missing; i++) {
            data.createMain(CategoryData.unique("M1"));
        }
    }

    @Given("three main categories exist, created out of name order, and one has a sub-category")
    public void threeMainsAndOneSub() {
        Category last = data.createMain(CategoryData.unique("M1O"));
        Category first = data.createMain(CategoryData.unique("M1B"));
        Category middle = data.createMain(CategoryData.unique("M1G"));
        subCategory = data.createSub(middle, CategoryData.unique("M1S"));
        sortedMainNames.addAll(List.of(first.name(), middle.name(), last.name()));
    }

    @Given("one category with the letter {string} and one with the letter {string} exist")
    public void accentedAndPlain(String accented, String plain) {
        data.createMain(CategoryData.unique("M1" + plain));
        data.createMain(CategoryData.unique("M1" + accented));   // "that category"
    }

    // ---------- When ----------

    @When("the admin creates a main category with a new name")
    public void createWithNewName() {
        create(ctx.adminToken(), CategoryData.unique("M1"));
    }

    @When("the admin creates a main category with a name of {int} characters")
    public void createWithLength(int length) {
        create(ctx.adminToken(), data.unusedNameOfLength(length));
    }

    @When("the admin creates a main category with the same name in upper case")
    public void createDuplicate() {
        create(ctx.adminToken(), data.current().name().toUpperCase());
    }

    @When("a main category is sent without a token")
    public void createWithoutToken() {
        create(null, CategoryData.unique("M1"));
    }

    @When("the client tries to create a main category")
    public void createAsClient() {
        create(ctx.clientToken(), CategoryData.unique("M1"));
    }

    @When("the admin opens the category list without any options")
    public void openList() {
        ctx.lastResponse = CategoryApi.list(ctx.api, ctx.adminToken(), null);
    }

    @When("the admin opens page {string} of the category list")
    public void openPage(String page) {
        ctx.lastResponse = CategoryApi.list(ctx.api, ctx.adminToken(), Map.of("page", page));
    }

    @When("the admin searches the category list for {string}")
    public void search(String text) {
        ctx.lastResponse = CategoryApi.list(ctx.api, ctx.adminToken(), Map.of("search", text, "size", "100"));
    }

    @When("the admin opens the main category list")
    public void openMainList() {
        ctx.lastResponse = CategoryApi.mainCategories(ctx.api, ctx.adminToken());
    }

    @When("the admin opens that category")
    public void openCategory() {
        ctx.lastResponse = CategoryApi.getCategory(ctx.api, ctx.adminToken(), data.current().id());
    }

    @When("the admin opens a category that does not exist")
    public void openMissingCategory() {
        ctx.lastResponse = CategoryApi.getCategory(ctx.api, ctx.adminToken(), MISSING_CATEGORY_ID);
    }

    @When("the admin renames that category")
    public void rename() {
        sentName = CategoryData.unique("M1N");
        ctx.lastResponse = CategoryApi.updateCategory(ctx.api, ctx.adminToken(), data.current().id(),
                CategoryData.body(sentName, null));
    }

    @When("the admin deletes that category")
    public void delete() {
        ctx.lastResponse = CategoryApi.deleteCategory(ctx.api, ctx.adminToken(), data.current().id());
    }

    // ---------- Then ----------

    @Then("the new main category should be returned with the name that was sent")
    public void createdCategoryReturned() {
        JsonNode category = ctx.lastResponse().data();
        assertTrue(category.path("id").asLong() > 0, "id should be generated. " + body());
        assertMainCategory(category, sentName);
    }

    @Then("no main category with the sent name should be saved")
    public void nothingSaved() {
        assertFalse(data.mainCategoryExists(sentName), "\"" + sentName + "\" should not be saved");
    }

    @Then("the category list should show page 1 with 10 categories in ID order")
    public void defaultPage() {
        JsonNode page = ctx.lastResponse().data();
        assertEquals(1, page.path("page").asInt(), "page. " + body());
        assertEquals(10, page.path("size").asInt(), "size. " + body());
        assertTrue(page.path("first").asBoolean(), "first. " + body());

        JsonNode categories = page.path("content");
        assertEquals(10, categories.size(), "categories on page 1. " + body());
        for (int i = 1; i < categories.size(); i++) {
            assertTrue(categories.get(i - 1).path("id").asLong() < categories.get(i).path("id").asLong(),
                    "categories should be in ascending ID order. " + body());
        }
    }

    @Then("the category totals should match the number of categories")
    public void totalsMatch() {
        int total = data.countAll();
        JsonNode page = ctx.lastResponse().data();
        assertEquals(total, page.path("totalElements").asInt(), "totalElements. " + body());
        assertEquals((total + 9) / 10, page.path("totalPages").asInt(), "totalPages. " + body());
    }

    @Then("the category details should be those of that main category")
    public void detailsShown() {
        JsonNode category = ctx.lastResponse().data();
        assertEquals(data.current().id(), category.path("id").asLong(), body());
        assertMainCategory(category, data.current().name());
    }

    @Then("the category details should show the new name")
    public void newNameShown() {
        JsonNode category = ctx.lastResponse().data();
        assertEquals(data.current().id(), category.path("id").asLong(), body());
        assertMainCategory(category, sentName);
    }

    @Then("the category response should contain no data")
    public void noData() {
        assertTrue(ctx.lastResponse().data().isMissingNode(), "data should not be present. " + body());
    }

    @Then("the main category list should contain only main categories")
    public void onlyMainCategories() {
        for (JsonNode category : ctx.lastResponse().data()) {
            assertTrue(category.path("parentId").isNull(), "not a main category: " + category);
            assertFalse(category.path("id").asLong() == subCategory.id(), "sub-category listed: " + category);
        }
    }

    @Then("the three main categories should be listed in name order")
    public void mainsInNameOrder() {
        // other people's categories may also be listed, so only ours are compared
        List<String> ours = new ArrayList<>();
        for (JsonNode category : ctx.lastResponse().data()) {
            String name = category.path("name").asText();
            if (sortedMainNames.contains(name)) {
                ours.add(name);
            }
        }
        assertEquals(sortedMainNames, ours, body());
    }

    @Then("the category list page should be empty")
    public void pageEmpty() {
        assertEquals(0, ctx.lastResponse().data().path("content").size(), body());
    }

    @Then("only categories with {string} in the name should be found, including the new one")
    public void onlyNamesWith(String text) {
        List<String> names = new ArrayList<>();
        for (JsonNode category : ctx.lastResponse().data().path("content")) {
            names.add(category.path("name").asText());
        }
        assertTrue(names.contains(data.current().name()), "the new category should be found: " + names);
        for (String name : names) {
            assertTrue(name.toLowerCase(Locale.ROOT).contains(text),
                    "\"" + name + "\" does not contain \"" + text + "\". Names: " + names);
        }
    }

    // ---------- helpers ----------

    private void create(String token, String name) {
        sentName = name;
        ctx.lastResponse = CategoryApi.createCategory(ctx.api, token, CategoryData.body(name, null));
        if (ctx.lastResponse.status() == 201) {
            // also when the app wrongly accepts it, so nothing is left behind
            data.deleteAfterScenario(ctx.lastResponse.data().path("id").asLong());
        }
    }

    private void assertMainCategory(JsonNode category, String name) {
        assertEquals(name, category.path("name").asText(), body());
        assertTrue(category.path("parentId").isNull(), "parentId should be null. " + body());
        assertTrue(category.path("parentName").isNull(), "parentName should be null. " + body());
    }

    private String body() {
        return "Response body: " + ctx.lastResponse().body();
    }
}
