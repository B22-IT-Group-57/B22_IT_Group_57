package lk.uom.qa.steps.category;

import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.category.CategoryFormPage;
import lk.uom.qa.pages.category.CategoryListPage;
import lk.uom.qa.support.category.CategoryData;
import lk.uom.qa.support.category.CategoryData.Category;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Category List, Add Category and Edit Category page steps (Member 1). */
public class CategoryUiSteps {
    private static final long MISSING_CATEGORY_ID = 999_999_999L;
    private static final String NO_PARENT = "—";               // shown for a main category
    private static final String RED = "rgb(220, 53, 69)";

    private final TestContext ctx;
    private final CategoryData data;
    private int categoriesBefore;
    private List<Long> firstPageIds;

    public CategoryUiSteps(TestContext ctx, CategoryData data) {
        this.ctx = ctx;
        this.data = data;
    }

    private CategoryListPage list() { return new CategoryListPage(ctx.page()); }
    private CategoryFormPage form() { return new CategoryFormPage(ctx.page()); }

    // ================= Given =================

    @Given("a main category {string} exists")
    public void mainExists(String label) {
        data.createLabelledMain(label);
    }

    @Given("a sub-category {string} exists under {string}")
    public void subExists(String label, String parentLabel) {
        data.createLabelledSub(label, parentLabel);
    }

    @Given("a main category with unrelated letters exists")
    public void unrelatedMainExists() {
        data.createMain(CategoryData.unique("M1"));
    }

    // ================= Category List page =================

    @When("a guest opens the category list page")
    @When("the admin opens the category list page")
    public void openList() {
        list().open();
    }

    @When("the admin goes to the next category page")
    public void nextPage() {
        list().goToNextPage();
    }

    @When("the admin searches the category page for part of those names in a different letter case")
    public void searchPartOfName() {
        // like "dOO" for Indoor and Outdoor: the middle of the name, with the case flipped
        String letters = data.scenarioLetters();
        list().search(letters.substring(0, 1) + letters.substring(1).toUpperCase());
    }

    @When("the admin searches the category page for a name that does not exist")
    public void searchNothing() {
        list().search(CategoryData.randomLetters(10));
    }

    @When("the admin searches the category page for the categories of this test")
    public void searchOwn() {
        list().search(data.scenarioLetters());
        assertThat(list().summary()).containsText("categories");
    }

    @When("the admin filters the category page by parent {string}")
    public void filterByParent(String label) {
        list().filterByParent(data.labelled(label).id());
    }

    @When("the admin clicks the Parent column header")
    public void sortByParent() {
        list().clickParentHeader();
    }

    @When("the admin clicks Reset on the category page")
    public void reset() {
        list().reset();
    }

    @When("the admin clicks Add Category")
    public void clickAdd() {
        list().clickAddCategory();
    }

    @When("the admin clicks Edit on {string}")
    public void clickEdit(String label) {
        Category category = data.labelled(label);
        list().search(category.name());
        list().clickEdit(category.id());
    }

    @When("the admin clicks Delete on {string}")
    public void clickDelete(String label) {
        Category category = data.labelled(label);
        list().search(category.name());
        list().clickDelete(category.id());
    }

    @When("the admin confirms the category deletion")
    public void confirmDelete() {
        list().confirmDelete();
    }

    @Then("the guest should be sent to the Admin login page")
    public void sentToAdminLogin() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/login$"));
        assertThat(list().table()).hasCount(0);
    }

    @Then("the category page should show 10 categories in ID order")
    public void firstPage() {
        assertThat(list().rows()).hasCount(10);
        firstPageIds = shownIds();
        assertAscending(firstPageIds);
        assertThat(list().summary()).hasText("Showing 1–10 of " + data.countAll() + " categories");
    }

    @Then("the category page should show the next categories in ID order")
    public void secondPage() {
        int total = data.countAll();
        int last = Math.min(20, total);
        String range = last == 11 ? "11" : "11–" + last;
        assertThat(list().summary()).hasText("Showing " + range + " of " + total + " categories");
        assertThat(list().rows()).hasCount(last - 10);

        List<Long> ids = new ArrayList<>(firstPageIds);
        ids.addAll(shownIds());
        assertAscending(ids);   // page 2 continues after page 1
    }

    @Then("only {string} and {string} should be listed on the category page")
    public void onlyTheseListed(String first, String second) {
        assertThat(list().names()).hasText(new String[] {
                data.labelled(first).name(), data.labelled(second).name()});
    }

    @Then("the category page should show {string} and no rows")
    public void emptyList(String message) {
        assertThat(list().emptyMessage()).hasText(message);
        assertThat(list().rows()).hasCount(0);
    }

    @Then("the categories should be listed with the parents {string}")
    public void parentsInOrder(String labels) {
        // "none" is a main category, e.g. "none, none, Garden, Outdoor"
        String[] expected = Arrays.stream(labels.split(", "))
                .map(label -> label.equals("none") ? NO_PARENT : data.labelled(label).name())
                .toArray(String[]::new);
        assertThat(list().parents()).hasText(expected);
    }

    @Then("{string} should be listed before {string}")
    public void listedBefore(String first, String second) {
        List<String> names = list().names().allTextContents();
        int a = names.indexOf(data.labelled(first).name());
        int b = names.indexOf(data.labelled(second).name());
        assertTrue(a >= 0 && b >= 0 && a < b, first + " should come before " + second + ". Names: " + names);
    }

    @Then("the category page should show the message {string}")
    public void alertShown(String message) {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/categories(\\?.*)?$"));
        assertThat(list().alert()).hasText(message);
    }

    @Then("the category {string} should be listed as a main category")
    public void listedAsMain(String label) {
        assertListed(data.realName(label), NO_PARENT);
    }

    @Then("the category {string} should be listed under {string}")
    public void listedUnder(String label, String parentLabel) {
        assertListed(data.realName(label), data.labelled(parentLabel).name());
    }

    @Then("the category {string} should no longer be listed")
    public void notListed(String label) {
        list().search(data.realName(label));
        assertThat(list().emptyMessage()).isVisible();
    }

    @Then("a prompt should ask to confirm deleting {string}")
    public void promptShown(String label) {
        assertThat(list().confirmPrompt()).isVisible();
        assertThat(list().confirmPrompt()).containsText(data.labelled(label).name());
    }

    @Then("the category search box and parent filter should be empty")
    public void filtersCleared() {
        assertThat(list().parentFilter()).hasValue("");
        assertThat(list().searchBox()).hasValue("");
    }

    // ================= Add / Edit Category page =================

    @Given("the admin has opened the Add Category page")
    public void openAdd() {
        categoriesBefore = data.countAll();
        form().openAdd();
    }

    @When("the admin opens the edit page of a category that does not exist")
    public void openMissingEdit() {
        form().openEdit(MISSING_CATEGORY_ID);
    }

    @When("the admin saves a category {string} without a parent")
    public void saveMain(String label) {
        save(data.realName(label));
    }

    @When("the admin saves a category {string} under {string}")
    public void saveSub(String label, String parentLabel) {
        form().selectParent(data.labelled(parentLabel).id());
        save(data.realName(label));
    }

    @When("the admin saves a category with the exact name {string}")
    public void saveExact(String name) {
        save(name);
    }

    @When("the admin saves a category with the name of {string} in upper case under {string}")
    public void saveDuplicate(String label, String parentLabel) {
        form().selectParent(data.labelled(parentLabel).id());
        save(data.labelled(label).name().toUpperCase());
    }

    @When("the admin changes the category name to {string} and saves")
    public void changeName(String label) {
        save(data.realName(label));
    }

    @Then("the Add Category page should open")
    public void addPageShown() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/categories/add$"));
        assertThat(form().form()).isVisible();
    }

    @Then("the Edit Category page of {string} should open")
    public void editPageShown(String label) {
        Category category = data.labelled(label);
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/categories/edit/" + category.id() + "$"));
        assertThat(form().name()).hasValue(category.name());
    }

    @Then("the category name error {string} should be shown in red")
    public void nameError(String message) {
        Locator error = form().nameError();
        assertThat(error).isVisible();
        assertThat(error).hasText(message);
        assertThat(error).hasCSS("color", RED);
    }

    @Then("the admin should stay on the Add Category page and no category should be saved")
    public void nothingSaved() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/admin/categories/add$"));
        assertEquals(categoriesBefore, data.countAll(), "number of categories");
    }

    @Then("the Parent Category options should include {string} and {string}")
    public void optionsInclude(String first, String second) {
        List<String> options = form().parentOptions().allTextContents();
        assertTrue(options.contains(data.labelled(first).name()), first + " is missing: " + options);
        assertTrue(options.contains(data.labelled(second).name()), second + " is missing: " + options);
    }

    @Then("the Parent Category options should not include {string} or {string}")
    public void optionsExclude(String first, String second) {
        List<String> options = form().parentOptions().allTextContents();
        assertFalse(options.contains(data.labelled(first).name()), first + " should not be listed: " + options);
        assertFalse(options.contains(data.labelled(second).name()), second + " should not be listed: " + options);
    }

    @Then("the edit page should say {string}")
    public void notFoundShown(String message) {
        assertThat(form().notFoundMessage()).isVisible();
        assertThat(form().notFoundMessage()).hasText(message);
        assertThat(form().form()).isHidden();
    }

    // ---------- helpers ----------

    private void save(String name) {
        data.deleteByNameAfterScenario(name.trim());   // also when the app wrongly accepts it
        form().enterName(name);
        form().save();
    }

    private void assertListed(String name, String parent) {
        list().search(name);
        assertThat(list().names()).hasText(new String[] {name});
        assertThat(list().parents()).hasText(new String[] {parent});
    }

    private List<Long> shownIds() {
        List<Long> ids = new ArrayList<>();
        for (String id : list().rows().locator("td:first-child").allTextContents()) {
            ids.add(Long.parseLong(id.trim()));
        }
        return ids;
    }

    private static void assertAscending(List<Long> ids) {
        for (int i = 1; i < ids.size(); i++) {
            assertTrue(ids.get(i - 1) < ids.get(i), "categories should be in ascending ID order: " + ids);
        }
    }
}
