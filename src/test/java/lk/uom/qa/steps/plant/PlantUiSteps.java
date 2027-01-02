package lk.uom.qa.steps.plant;

import com.fasterxml.jackson.databind.JsonNode;
import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.plant.PlantFormPage;
import lk.uom.qa.pages.plant.PlantListPage;
import lk.uom.qa.support.category.CategoryData;
import lk.uom.qa.support.plant.PlantData;
import lk.uom.qa.support.plant.PlantData.Plant;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plant List, Add Plant and Edit Plant page steps (Member 2). */
public class PlantUiSteps {
    private static final long MISSING_PLANT_ID = 999_999_999L;
    private static final String DEFAULT_PRICE = "12.50";
    private static final int DEFAULT_QUANTITY = 10;

    private final TestContext ctx;
    private final PlantData data;
    private final CategoryData categories;
    private int plantsBefore;

    public PlantUiSteps(TestContext ctx, PlantData data, CategoryData categories) {
        this.ctx = ctx;
        this.data = data;
        this.categories = categories;
    }

    private PlantListPage list() { return new PlantListPage(ctx.page()); }
    private PlantFormPage form() { return new PlantFormPage(ctx.page()); }

    // ================= Given =================

    @Given("an admin plant {string} exists")
    public void plantExists(String label) {
        data.createLabelled(label, data.subCategory(), DEFAULT_PRICE, DEFAULT_QUANTITY);
    }

    @Given("an admin plant {string} exists in {string}")
    public void plantExistsIn(String label, String categoryLabel) {
        data.createLabelled(label, categories.labelled(categoryLabel), DEFAULT_PRICE, DEFAULT_QUANTITY);
    }

    @Given("an admin plant {string} exists with price {string}")
    public void plantWithPrice(String label, String price) {
        data.createLabelled(label, data.subCategory(), price, DEFAULT_QUANTITY);
    }

    @Given("an admin plant {string} exists with quantity {int}")
    public void plantWithQuantity(String label, int quantity) {
        data.createLabelled(label, data.subCategory(), DEFAULT_PRICE, quantity);
    }

    @Given("an admin plant with unrelated letters exists")
    public void unrelatedPlant() {
        data.createPlant(PlantData.unique("Aloe"));
    }

    // ================= Plant List page =================

    @When("a guest opens the admin plant list page")
    public void guestOpensList() {
        list().open();
    }

    @When("the admin opens the plant list page")
    public void openList() {
        list().open();
        // the first load must finish, or it could replace the result of the next action
        assertThat(list().table()).not().containsText("Loading");
    }

    @When("the admin goes to the next plant page")
    public void nextPage() {
        list().goToNextPage();
    }

    @When("the admin searches the plant page for part of those names in a different letter case")
    public void searchPartOfName() {
        // like "fERN" for Boston Fern: part of the name, with the case changed
        String letters = categories.scenarioLetters();
        list().search(letters.substring(0, 1) + letters.substring(1).toUpperCase());
    }

    @When("the admin searches the plant page for a name that does not exist")
    public void searchNothing() {
        list().search(CategoryData.randomLetters(12));
    }

    @When("the admin searches the plant page for the plants of this test")
    public void searchOwn() {
        list().search(categories.scenarioLetters());
    }

    @When("the admin filters the plant page by category {string}")
    public void filterByCategory(String label) {
        list().filterByCategory(categories.labelled(label).id());
    }

    @When("the admin clicks the Price column header")
    public void sortByPrice() {
        list().clickPriceHeader();
    }

    @When("the admin clicks Add Plant")
    public void clickAdd() {
        list().clickAddPlant();
    }

    @When("the admin clicks Edit on the plant {string}")
    public void clickEdit(String label) {
        Plant plant = data.labelled(label);
        list().search(plant.name());
        list().clickEdit(plant.id());
    }

    @Then("the guest should see the Admin login page instead of the plant list")
    public void sentToAdminLogin() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/login$"));
        assertThat(list().table()).hasCount(0);
    }

    @Then("the plant page should show the first 10 plants in name order with their category, price and quantity")
    public void firstPage() {
        int total = data.countAll();
        assertThat(list().summary()).hasText("Showing 1–10 of " + total + " plants");
        assertRows(data.firstPlants(10));
    }

    @Then("the plant page should show the plants that come after the first 10")
    public void secondPage() {
        int total = data.countAll();
        int last = Math.min(20, total);
        String range = last == 11 ? "11" : "11–" + last;
        List<JsonNode> expected = data.firstPlants(20);
        // the rows are checked first: a skipped plant is the clearest message
        assertRows(expected.subList(10, expected.size()));
        assertThat(list().summary()).hasText("Showing " + range + " of " + total + " plants");
    }

    @Then("only {string} and {string} should be listed on the plant page")
    public void onlyTheseListed(String first, String second) {
        assertThat(list().names()).hasText(new String[] {
                data.labelled(first).name(), data.labelled(second).name()});
    }

    @Then("the plant page should show {string} and no rows")
    public void emptyList(String message) {
        assertThat(list().emptyMessage()).hasText(message);
        assertThat(list().rows()).hasCount(0);
    }

    @Then("the plant {string} should show quantity {int} with a {string} badge")
    public void lowBadgeShown(String label, int quantity, String badge) {
        long id = data.labelled(label).id();
        assertThat(list().quantity(id)).hasText(String.valueOf(quantity));
        assertThat(list().lowBadge(id)).hasText(badge);
    }

    @Then("the plant {string} should show quantity {int} without a badge")
    public void noBadge(String label, int quantity) {
        long id = data.labelled(label).id();
        assertThat(list().quantity(id)).hasText(String.valueOf(quantity));
        assertThat(list().lowBadge(id)).hasCount(0);
    }

    @Then("the API should report {string} as low stock, but not {string} or {string}")
    public void lowStockInApi(String low, String second, String third) {
        assertLowStock(low, true);
        assertLowStock(second, false);
        assertLowStock(third, false);
    }

    @Then("only the plant {string} should have a Low badge on the plant page")
    public void onlyLowBadge(String label) {
        // the whole list is compared, so a wrong badge is named in the failure
        assertThat(list().namesWithLowBadge()).hasText(new String[] {data.labelled(label).name()});
    }

    @Then("the plants should be listed in the order {string}")
    public void listedInOrder(String labels) {
        assertThat(list().names()).hasText(Arrays.stream(labels.split(", "))
                .map(label -> data.labelled(label).name())
                .toArray(String[]::new));
    }

    @Then("the plant prices should be shown as {string}")
    public void pricesShown(String prices) {
        assertThat(list().prices()).hasText(prices.split(", "));
    }

    @Then("the plant page should show the message {string}")
    public void alertShown(String message) {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/plants(\\?.*)?$"));
        assertThat(list().alert()).hasText(message);
    }

    @Then("the plant {string} should be listed in {string} with price {string} and quantity {string}")
    public void listedWith(String label, String categoryLabel, String price, String quantity) {
        assertOnlyRow(data.realName(label));
        assertThat(list().categories()).hasText(new String[] {categories.labelled(categoryLabel).name()});
        assertThat(list().prices()).hasText(new String[] {price});
        assertThat(list().quantities()).hasText(new String[] {quantity});
    }

    @Then("the plant {string} should be listed with price {string}")
    public void listedWithPrice(String label, String price) {
        assertOnlyRow(data.realName(label));
        assertThat(list().prices()).hasText(new String[] {price});
    }

    @Then("the plant {string} should not be listed")
    public void notListed(String label) {
        list().search(data.realName(label));
        assertThat(list().emptyMessage()).isVisible();
        assertThat(list().rows()).hasCount(0);
    }

    // ================= Add / Edit Plant page =================

    @Given("the admin has opened the Add Plant page")
    public void openAdd() {
        plantsBefore = data.countAll();
        form().openAdd();
        assertThat(form().form()).isVisible();   // shown when the categories are loaded
    }

    @When("the admin opens the edit page of a plant that does not exist")
    public void openMissingEdit() {
        form().openEdit(MISSING_PLANT_ID);
    }

    @When("the admin saves a plant {string} in {string} with price {string} and quantity {string}")
    public void savePlant(String label, String categoryLabel, String price, String quantity) {
        fill(data.realName(label), categoryLabel, price, quantity);
        form().save();
    }

    @When("the admin saves a plant with the exact name {string} in {string} with price {string} and quantity {string}")
    public void saveExactName(String name, String categoryLabel, String price, String quantity) {
        fill(name, categoryLabel, price, quantity);
        form().save();
    }

    @When("the admin saves the plant form with every field empty")
    public void saveEmpty() {
        form().save();
    }

    @When("the admin fills in a plant {string} in {string} with price {string} and quantity {string} and clicks Cancel")
    public void fillAndCancel(String label, String categoryLabel, String price, String quantity) {
        fill(data.realName(label), categoryLabel, price, quantity);
        form().cancel();
    }

    @When("the admin changes the plant price to {string} and saves")
    public void changePrice(String price) {
        form().enterPrice(price);
        form().save();
    }

    @Then("the Add Plant page should open")
    public void addPageShown() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/plants/add$"));
        assertThat(form().form()).isVisible();
    }

    @Then("the Edit Plant page of {string} should open with its values filled in")
    public void editPageShown(String label) {
        Plant plant = data.labelled(label);
        JsonNode saved = data.saved(plant);
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/plants/edit/" + plant.id() + "$"));
        assertThat(form().name()).hasValue(plant.name());
        assertThat(form().category()).hasValue(saved.path("categoryId").asText());
        assertThat(form().price()).hasValue(money(saved));
        assertThat(form().quantity()).hasValue(saved.path("quantity").asText());
    }

    @Then("the plant Category options should include {string} and {string}")
    public void optionsInclude(String first, String second) {
        List<String> options = form().categoryOptions().allTextContents();
        assertTrue(options.contains(categories.labelled(first).name()), first + " is missing: " + options);
        assertTrue(options.contains(categories.labelled(second).name()), second + " is missing: " + options);
    }

    @Then("the plant Category options should not include {string} or {string}")
    public void optionsExclude(String first, String second) {
        List<String> options = form().categoryOptions().allTextContents();
        assertFalse(options.contains(categories.labelled(first).name()), first + " should not be listed: " + options);
        assertFalse(options.contains(categories.labelled(second).name()), second + " should not be listed: " + options);
    }

    @Then("the error below {string} on the plant form should be {string}")
    public void fieldError(String field, String message) {
        Locator error = switch (field) {
            case "Plant Name" -> form().nameError();
            case "Category" -> form().categoryError();
            case "Price" -> form().priceError();
            case "Quantity" -> form().quantityError();
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };
        assertThat(error).isVisible();
        assertThat(error).hasText(message);
    }

    @Then("the admin should stay on the Add Plant page and no plant should be saved")
    public void nothingSaved() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/plants/add$"));
        assertEquals(plantsBefore, data.countAll(), "number of plants");
    }

    @Then("the admin should be back on the plant list page")
    public void backOnList() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/plants$"));
        assertThat(list().table()).not().containsText("Loading");
    }

    @Then("the plant edit page should say {string}")
    public void notFoundShown(String message) {
        assertThat(form().notFoundMessage()).isVisible();
        assertThat(form().notFoundMessage()).hasText(message);
        assertThat(form().form()).isHidden();
    }

    // ---------- helpers ----------

    private void fill(String name, String categoryLabel, String price, String quantity) {
        data.deleteByNameAfterScenario(name.trim());   // also when the app wrongly accepts it
        form().fill(name, categories.labelled(categoryLabel).id(), price, quantity);
    }

    private void assertLowStock(String label, boolean expected) {
        JsonNode plant = data.listed(data.labelled(label));
        assertTrue(plant.path("lowStock").isBoolean(), "lowStock is missing: " + plant);
        assertEquals(expected, plant.path("lowStock").asBoolean(), "lowStock of " + label + ": " + plant);
    }

    private void assertOnlyRow(String name) {
        assertThat(list().table()).not().containsText("Loading");
        list().search(name);
        assertThat(list().names()).hasText(new String[] {name});
    }

    /** The rows must show exactly these plants, in this order. */
    private void assertRows(List<JsonNode> plants) {
        assertThat(list().names()).hasText(texts(plants, "name"));
        assertThat(list().categories()).hasText(texts(plants, "categoryName"));
        assertThat(list().prices()).hasText(plants.stream().map(PlantUiSteps::groupedMoney).toArray(String[]::new));
        assertThat(list().quantities()).hasText(plants.stream()
                .map(plant -> String.format(Locale.US, "%,d", plant.path("quantity").asLong()))
                .toArray(String[]::new));
    }

    private static String[] texts(List<JsonNode> plants, String field) {
        return plants.stream().map(plant -> plant.path(field).asText()).toArray(String[]::new);
    }

    /** As the form shows it: 1250.00 */
    private static String money(JsonNode plant) {
        return String.format(Locale.US, "%.2f", plant.path("price").decimalValue());
    }

    /** As the list shows it: 1,250.00 */
    private static String groupedMoney(JsonNode plant) {
        return String.format(Locale.US, "%,.2f", plant.path("price").decimalValue());
    }
}
