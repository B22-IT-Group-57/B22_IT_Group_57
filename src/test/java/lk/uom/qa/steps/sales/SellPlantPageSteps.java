package lk.uom.qa.steps.sales;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.sales.SellPlantPage;
import lk.uom.qa.support.sales.SalesData;

import java.util.List;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SellPlantPageSteps {
    private final TestContext ctx;
    private final SalesData data;

    public SellPlantPageSteps(TestContext ctx, SalesData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @When("the admin opens the Sell Plant page")
    public void adminOpensSellPlantPage() {
        sellPlantPage().open();
    }

    @When("the admin enters quantity {int} for that plant on the Sell Plant page")
    public void adminEntersQuantity(int quantity) {
        sellPlantPage().open();
        sellPlantPage().choosePlant(data.plant.id());
        sellPlantPage().enterQuantity(quantity);
    }

    @When("the admin tries to sell {int} of that plant on the Sell Plant page")
    public void adminTriesToSell(int quantity) {
        adminEntersQuantity(quantity);
        sellPlantPage().clickSell();
    }

    @When("the admin tries to sell {int} without choosing a plant on the Sell Plant page")
    public void adminTriesToSellWithoutPlant(int quantity) {
        sellPlantPage().open();
        sellPlantPage().enterQuantity(quantity);
        sellPlantPage().clickSell();
    }

    @Then("the admin is on the Sell Plant page")
    public void adminIsOnSellPlantPage() {
        assertThat(ctx.page()).hasURL(Pattern.compile("/admin/sales/new$"));
    }

    @Then("the quantity field is empty")
    public void quantityIsEmpty() {
        assertThat(sellPlantPage().quantity()).hasValue("");
    }

    @Then("the Sell and Cancel buttons are shown")
    public void sellAndCancelShown() {
        assertThat(sellPlantPage().sellButton()).hasText("Sell");
        assertThat(sellPlantPage().cancelButton()).hasText("Cancel");
    }

    @Then("a breadcrumb link back to Sales is shown")
    public void breadcrumbShown() {
        assertThat(sellPlantPage().salesBreadcrumb()).hasText("Sales");
    }

    @Then("the quantity error {string} is shown")
    public void quantityErrorShown(String message) {
        assertThat(sellPlantPage().quantityError()).isVisible();
        assertThat(sellPlantPage().quantityError()).hasText(message);
    }

    @Then("the plant error {string} is shown")
    public void plantErrorShown(String message) {
        assertThat(sellPlantPage().plantError()).isVisible();
        assertThat(sellPlantPage().plantError()).hasText(message);
    }

    @Then("the sale summary line is not shown")
    public void summaryLineNotShown() {
        assertThat(sellPlantPage().summaryLine()).isHidden();
    }

    @Then("the plant dropdown starts with {string}")
    public void dropdownStartsWith(String text) {
        assertThat(sellPlantPage().plantOptions().first()).hasText(text);
        assertThat(sellPlantPage().plantDropdown()).hasValue("");
    }

    @Then("the plant dropdown shows that plant with stock {string}")
    public void dropdownShowsPlant(String stock) {
        assertThat(sellPlantPage().plantOption(data.plant.id()))
                .hasText(data.plant.name() + " (Stock: " + stock + ")");
    }

    @Then("the plant dropdown does not show the out-of-stock plant")
    public void dropdownHidesOutOfStockPlant() {
        assertThat(sellPlantPage().plantOption(data.otherPlant.id())).hasCount(0);
    }

    @Then("the plant dropdown is sorted by plant name")
    public void dropdownIsSorted() {
        List<String> names = sellPlantPage().plantOptions().allTextContents().stream()
                .skip(1)                                              // "Select a plant"
                .map(option -> option.replaceAll(" \\(Stock: .*\\)$", ""))
                .toList();
        assertEquals(names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), names);
    }

    private SellPlantPage sellPlantPage() {
        return new SellPlantPage(ctx.page());
    }
}
