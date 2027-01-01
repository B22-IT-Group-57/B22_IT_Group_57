package lk.uom.qa.steps.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.api.catalog.CatalogSetupApi;
import lk.uom.qa.api.catalog.PurchaseApi;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.catalog.BuyPlantPage;
import lk.uom.qa.pages.catalog.ClientLoginPage;
import lk.uom.qa.pages.catalog.MyPurchasesPage;
import lk.uom.qa.pages.catalog.PlantCatalogPage;
import lk.uom.qa.pages.catalog.PlantDetailsPage;
import lk.uom.qa.support.catalog.CatalogData;
import lk.uom.qa.support.catalog.CatalogData.Category;
import lk.uom.qa.support.catalog.CatalogData.Plant;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Plant Catalog, Plant Details, Buy Plant and My Purchases page steps (Member 6). */
public class CatalogUiSteps {
    private static final long MISSING_PLANT_ID = 999_999_999L;
    private static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");
    private static final DateTimeFormatter SHOWN_DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.UK);

    private final TestContext ctx;
    private final CatalogData data;

    public CatalogUiSteps(TestContext ctx, CatalogData data) {
        this.ctx = ctx;
        this.data = data;
    }

    private PlantCatalogPage catalog()   { return new PlantCatalogPage(ctx.page()); }
    private PlantDetailsPage details()   { return new PlantDetailsPage(ctx.page()); }
    private BuyPlantPage buyPage()       { return new BuyPlantPage(ctx.page()); }
    private MyPurchasesPage purchases()  { return new MyPurchasesPage(ctx.page()); }

    // ================= Plant Catalog page =================

    @When("a guest opens the plant catalog page")
    public void openCatalog() {
        catalog().open();
    }

    @When("a guest searches for that plant on the catalog page")
    public void searchOnPage() {
        PlantCatalogPage page = catalog();
        page.open();
        page.search(data.current().name());
    }

    @When("a guest filters the catalog page by that main category")
    public void filterOnPage() {
        Category main = (Category) ctx.data.get("filterMain");
        PlantCatalogPage page = catalog();
        page.open();
        page.filterByCategory(main.id());
    }

    @When("the guest goes to the next catalog page")
    public void nextPage() {
        catalog().goToNextPage();
    }

    @When("the guest clicks Buy on that plant")
    public void clickBuy() {
        catalog().buyButton(data.current().id()).click();
    }

    @Then("only that plant is shown")
    public void onlyThatPlantShown() {
        assertThat(catalog().plantNames()).hasText(new String[] {data.current().name()});
    }

    @Then("the catalog page should show 12 plants and the summary for page 1")
    public void firstPageShown() {
        int total = data.catalogSize();
        assertThat(catalog().plantCards()).hasCount(12);
        assertThat(catalog().summary()).hasText("Showing 1–12 of " + total + " plants");
    }

    @Then("the catalog page should show the rest of the plants and the summary for page 2")
    public void secondPageShown() {
        int total = data.catalogSize();
        int last = Math.min(24, total);
        assertThat(catalog().plantCards()).hasCount(last - 12);
        assertThat(catalog().summary()).hasText("Showing 13–" + last + " of " + total + " plants");
    }

    /** colour: red, orange or green (the Bootstrap classes the SRS colours map to). */
    @Then("that plant should show a {string} stock badge reading {string}")
    public void badgeShows(String colour, String text) {
        String cssClass = switch (colour) {
            case "red" -> "text-bg-danger";
            case "orange" -> "badge-orange";
            case "green" -> "text-bg-success";
            default -> throw new IllegalArgumentException("Unknown colour: " + colour);
        };
        var badge = catalog().stockBadge(data.current().id());
        assertThat(badge).hasText(text);
        assertThat(badge).hasClass(Pattern.compile("(^|\\s)" + cssClass + "(\\s|$)"));
    }

    @Then("the Buy button of that plant should be disabled")
    public void buyDisabled() {
        assertThat(catalog().buyButton(data.current().id())).isDisabled();
    }

    @Then("the Buy button of that plant should be enabled")
    public void buyEnabled() {
        assertThat(catalog().buyButton(data.current().id())).isEnabled();
    }

    @Then("only the plants of that main category should be shown")
    public void onlyMainPlants() {
        Category main = (Category) ctx.data.get("filterMain");
        @SuppressWarnings("unchecked")
        List<Plant> expected = (List<Plant>) ctx.data.get("filterPlants");
        List<String> names = new ArrayList<>();
        expected.forEach(p -> names.add(p.name()));

        // the grid shows names A to Z, and our plant names sort in creation order ("A" before "B")
        assertThat(catalog().plantNames()).hasText(names.toArray(new String[0]));
        int count = expected.size();
        for (int i = 0; i < count; i++) {
            assertThat(catalog().plantCategories().nth(i)).containsText(main.name() + " > ");
        }
    }

    // ================= Login on the way to Buy =================

    @Then("the guest should be sent to the login page")
    public void sentToLogin() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/login.*"));
    }

    @When("the guest logs in as the client")
    public void guestLogsIn() {
        new ClientLoginPage(ctx.page()).logIn(Config.clientUsername(), Config.clientPassword());
    }

    @Then("the Buy Plant page of that plant should be shown")
    public void buyPageShown() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/client/plants/" + data.current().id() + "/buy$"));
        assertThat(buyPage().plantName()).hasText(data.current().name());
    }

    // ================= Plant Details page =================

    @When("a guest opens the details page of that plant")
    public void openDetails() {
        details().open(data.current().id());
    }

    @When("a guest opens the details page of a plant that does not exist")
    public void openMissingDetails() {
        details().open(MISSING_PLANT_ID);
    }

    @Then("the details page should show the plant's name, category path, price, stock badge and an enabled Buy button")
    public void detailsShown() {
        Plant plant = data.current();
        PlantDetailsPage page = details();
        assertThat(page.name()).hasText(plant.name());
        assertThat(page.category()).hasText(plant.categoryPath());
        assertThat(page.price()).hasText(money(plant.price()));
        assertThat(page.stockBadge()).hasText("In Stock");
        assertThat(page.buyButton()).isEnabled();
    }

    @Then("the page should say {string}")
    public void notFoundShown(String message) {
        assertThat(details().notFoundMessage()).isVisible();
        assertThat(details().notFoundMessage()).hasText(message);
    }

    // ================= Buy Plant page =================

    @When("the client opens the Buy Plant page of that plant")
    public void openBuy() {
        BuyPlantPage page = buyPage();
        page.open(data.current().id());
        assertThat(page.plantName()).hasText(data.current().name());   // wait until loaded
    }

    @When("the client enters the quantity {string}")
    public void enterQuantity(String quantity) {
        buyPage().enterQuantity(quantity);
    }

    @When("the client confirms the purchase")
    public void confirmPurchase() {
        buyPage().confirm();
    }

    @When("the client buys {string} of that plant on the Buy Plant page")
    public void buyOnPage(String quantity) {
        openBuy();
        enterQuantity(quantity);
        confirmPurchase();
    }

    @Then("the total price should be the unit price times {int}")
    public void totalIs(int quantity) {
        assertThat(buyPage().totalPrice()).hasText(money(data.current().price() * quantity));
    }

    @Then("the quantity error {string} should be shown")
    public void quantityError(String message) {
        assertThat(buyPage().quantityError()).isVisible();
        assertThat(buyPage().quantityError()).hasText(message);
    }

    @Then("the client should stay on the Buy Plant page")
    public void stillOnBuyPage() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/client/plants/" + data.current().id() + "/buy$"));
    }

    @Then("the Confirm Purchase button should be disabled with the message {string}")
    public void confirmDisabled(String message) {
        assertThat(buyPage().outOfStockMessage()).isVisible();
        assertThat(buyPage().outOfStockMessage()).hasText(message);
        assertThat(buyPage().confirmButton()).isDisabled();
    }

    // ================= My Purchases page =================

    @When("the client opens the My Purchases page")
    public void openPurchases() {
        purchases().open();
    }

    @When("the admin deletes the sale of the client's purchase")
    public void adminDeletesSale() {
        long id = data.lastPurchase().path("id").asLong();   // a sale has the same id as its purchase
        ApiResult result = CatalogSetupApi.deleteSale(ctx.api, data.adminToken(), id);
        if (result.status() != 200) {
            throw new IllegalStateException("Precondition failed: could not delete sale " + id + ". " + result.body());
        }
    }

    @Then("the My Purchases page should show the message {string}")
    public void purchasesAlert(String message) {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*/client/purchases.*"));
        assertThat(purchases().alert()).containsText(message);
    }

    @Then("the new purchase of {int} items of that plant should be listed")
    public void newPurchaseListed(int quantity) {
        JsonNode latest = PurchaseApi.myPurchases(ctx.api, ctx.clientToken(), Map.of()).data().path("content").get(0);
        long id = latest.path("id").asLong();
        assertThat(purchases().plantName(id)).hasText(data.current().name());
        assertThat(purchases().quantity(id)).hasText(String.valueOf(quantity));
    }

    @Then("the purchase should be listed with its plant, quantity, unit price, total and date in Sri Lanka time")
    public void purchaseRow() {
        Plant plant = data.current();
        JsonNode purchase = data.lastPurchase();
        long id = purchase.path("id").asLong();
        int quantity = purchase.path("quantity").asInt();
        String expectedDate = SHOWN_DATE.format(
                Instant.parse(purchase.path("purchaseDate").asText()).atZone(SRI_LANKA));

        MyPurchasesPage page = purchases();
        assertThat(page.plantName(id)).hasText(plant.name());
        assertThat(page.quantity(id)).hasText(String.valueOf(quantity));
        assertThat(page.unitPrice(id)).hasText(money(plant.price()));
        assertThat(page.total(id)).hasText(money(plant.price() * quantity));
        assertThat(page.date(id)).hasText(expectedDate);
    }

    @Then("the empty purchases message {string} should be shown")
    public void emptyShown(String message) {
        assertThat(purchases().emptyMessage()).isVisible();
        assertThat(purchases().emptyMessage()).containsText(message);
    }

    @Then("the deleted purchase should not be listed")
    public void deletedNotListed() {
        long id = data.lastPurchase().path("id").asLong();
        // wait until the list has loaded (the summary appears) before checking the row is gone
        assertThat(ctx.page().getByTestId("list-summary")).containsText("Showing");
        assertThat(purchases().row(id)).hasCount(0);
    }

    // ---------- helpers ----------

    /** Money as the pages show it: 1,250.00 */
    private static String money(double amount) {
        return String.format(Locale.US, "%,.2f", amount);
    }
}
