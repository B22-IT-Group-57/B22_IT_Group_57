package lk.uom.qa.steps.sales;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.sales.AdminLoginPage;
import lk.uom.qa.pages.sales.SalesPage;
import lk.uom.qa.support.sales.SalesData;
import lk.uom.qa.support.sales.TestPlant;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SalesPageSteps {
    private static final DateTimeFormatter SRI_LANKA_TIME = DateTimeFormatter
            .ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH)
            .withZone(ZoneId.of("Asia/Colombo"));

    private final TestContext ctx;
    private final SalesData data;
    private String sortedPlantsPrefix;       // shared start of the names of the plants being sorted
    private List<String> salesBeforeFilter;

    public SalesPageSteps(TestContext ctx, SalesData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @Given("the admin is on the Sales page with the customer type {string}")
    public void adminIsOnSalesPage(String customerType) {
        salesPage().open();
        assertThat(salesPage().selectedCustomerType()).hasText(customerType);
    }

    @Given("the system has no sales")
    public void systemHasNoSales() {
        salesPage().simulateNoSales();
    }

    @Given("these plants have been sold in this order:")
    public void plantsSoldInOrder(DataTable table) {
        sortedPlantsPrefix = "M3 " + SalesData.uniqueCode() + " ";
        for (Map<String, String> row : table.asMaps()) {
            int quantity = Integer.parseInt(row.get("quantity"));
            TestPlant plant = data.createPlant(
                    sortedPlantsPrefix + row.get("plant"), row.get("price"), quantity);
            data.sellAsAdmin(plant, quantity);
        }
    }

    @When("the admin opens the Sales page")
    public void adminOpensSalesPage() {
        salesPage().open();
    }

    @When("a guest opens the Sales page")
    public void guestOpensSalesPage() {
        salesPage().open();
    }

    @When("the admin opens the Sales page with the sold from date {string} in the address")
    public void adminOpensSalesPageWithDate(String date) {
        salesPage().openWithSoldFrom(date);
    }

    @When("the admin searches the Sales page for {string}")
    public void adminSearches(String text) {
        salesPage().open();
        salesPage().search(text);
    }

    @When("the admin searches the Sales page for part of that plant name in lower case")
    public void adminSearchesPartOfName() {
        String part = data.plant.name().substring(3).toLowerCase();   // drops "M3 "
        salesPage().open();
        salesPage().search(part);
    }

    @When("the admin changes the customer type to {string}")
    public void adminChangesCustomerType(String type) {
        salesPage().chooseCustomerType(type);
    }

    @When("the admin filters the sales sold from {string} to {string}")
    public void adminFiltersByDates(String from, String to) {
        salesBeforeFilter = salesPage().listedSaleIds();
        salesPage().filterByDates(from, to);
    }

    @When("the admin sorts the sales of those plants by total price from low to high")
    public void adminSortsByTotalPrice() {
        salesPage().open();
        salesPage().search(sortedPlantsPrefix.trim());
        salesPage().clickTotalPriceHeader();   // the first click sorts ascending (SRS v2.2 section 2.4)
    }

    @When("the admin chooses to delete that sale on the Sales page")
    public void adminChoosesDelete() {
        salesPage().open();
        salesPage().clickDelete(adminSaleId());
    }

    @When("the admin confirms the delete")
    public void adminConfirmsDelete() {
        salesPage().confirmDelete();
    }

    @When("the admin clicks the Sell Plant button")
    public void adminClicksSellPlant() {
        salesPage().clickSellPlant();
    }

    @Then("the Sell Plant button is shown")
    public void sellPlantButtonShown() {
        assertThat(salesPage().sellPlantButton()).isVisible();
    }

    @Then("the sales table has the columns:")
    public void tableHasColumns(List<String> columns) {
        assertThat(salesPage().columnHeaders()).hasText(columns.toArray(new String[0]));
    }

    @Then("the message {string} is shown on the Sales page")
    public void messageShown(String message) {
        assertThat(salesPage().title()).hasText("Sales");
        assertThat(salesPage().text(message)).isVisible();
    }

    @Then("no error message is shown on the Sales page")
    public void noErrorShown() {
        assertThat(salesPage().alert()).isEmpty();
    }

    @Then("the sold to date error is:")
    public void soldToError(String message) {
        assertThat(salesPage().soldToError()).isVisible();
        assertThat(salesPage().soldToError()).hasText(message);
    }

    @Then("the delete dialog for that plant asks:")
    public void deleteDialogAsks(String question) {
        assertThat(salesPage().confirmMessage()).hasText(question.replace("{plant}", data.plant.name()));
    }

    @Then("the admin login page is shown")
    public void adminLoginPageShown() {
        AdminLoginPage loginPage = new AdminLoginPage(ctx.page());
        assertThat(ctx.page()).hasURL(Pattern.compile("/admin/login"));
        assertThat(loginPage.title()).hasText("Admin Login");
    }

    @Then("every sale on the page has a Delete button")
    public void everySaleHasDelete() {
        int sales = salesPage().listedSaleIds().size();
        assertThat(salesPage().deleteButtons()).hasCount(sales);
    }

    @Then("every sold date is shown in Sri Lanka time")
    public void soldDatesInSriLankaTime() {
        String[] expected = salesPage().soldDatesUtc().stream()
                .map(utc -> SRI_LANKA_TIME.format(Instant.parse(utc)))
                .toArray(String[]::new);
        assertThat(salesPage().soldDates()).hasText(expected);
    }

    @Then("at most {int} sales are listed, newest first")
    public void newestFirst(int max) {
        List<Instant> dates = salesPage().soldDatesUtc().stream().map(Instant::parse).toList();
        assertTrue(dates.size() <= max, "Sales listed: " + dates.size());
        assertEquals(dates.stream().sorted(Comparator.reverseOrder()).toList(), dates);
    }

    @Then("the admin sale of that plant shows an {string} badge")
    public void adminSaleShowsBadge(String badge) {
        assertThat(salesPage().adminBadgeOf(adminSaleId())).hasText(badge);
    }

    @Then("the client purchase of that plant shows the client's username")
    public void clientPurchaseShowsUsername() {
        assertThat(salesPage().customerOf(clientSaleId())).hasText(Config.clientUsername());
    }

    @Then("the admin sale of that plant is listed on the Sales page")
    public void adminSaleListed() {
        assertThat(salesPage().saleRow(adminSaleId())).isVisible();
    }

    @Then("the client purchase of that plant is listed on the Sales page")
    public void clientPurchaseListed() {
        assertThat(salesPage().saleRow(clientSaleId())).isVisible();
    }

    @Then("only the sales of that plant are listed on the Sales page")
    public void onlySalesOfThatPlant() {
        assertThat(salesPage().plantNames()).hasText(new String[] {data.plant.name()});
    }

    @Then("only sales with customer {string} are listed on the Sales page")
    public void onlySalesWithCustomer(String customer) {
        // the client purchase is listed before the search, so this waits for the search to finish
        assertThat(salesPage().saleRow(clientSaleId())).hasCount(0);
        assertThat(salesPage().saleRows().first()).isVisible();
        List<String> customers = salesPage().customers().allInnerTexts();
        assertTrue(customers.stream().allMatch(customer::equals),
                "Customers listed: " + customers);
    }

    @Then("no sales with customer {string} are listed on the Sales page")
    public void noSalesWithCustomer(String customer) {
        assertThat(salesPage().saleRow(adminSaleId())).hasCount(0);
        assertThat(salesPage().saleRows().first()).isVisible();
        List<String> customers = salesPage().customers().allInnerTexts();
        assertTrue(customers.stream().noneMatch(customer::equals),
                "Customers listed: " + customers);
    }

    @Then("the sales listed on the page do not change")
    public void listedSalesUnchanged() {
        assertEquals(salesBeforeFilter, salesPage().listedSaleIds());
    }

    @Then("the sales are listed in this order:")
    public void salesListedInOrder(DataTable table) {
        List<Map<String, String>> rows = table.asMaps();
        assertThat(salesPage().plantNames()).hasText(rows.stream()
                .map(row -> sortedPlantsPrefix + row.get("plant")).toArray(String[]::new));
        assertThat(salesPage().totalPrices()).hasText(rows.stream()
                .map(row -> row.get("total price")).toArray(String[]::new));
    }

    @Then("no sales are listed on the Sales page")
    public void noSalesListed() {
        assertThat(salesPage().saleRows()).hasCount(0);
    }

    @Then("the Sales page shows a sale of {int} of that plant to {string}")
    public void salesPageShowsSale(int quantity, String customer) {
        long id = adminSaleId();
        assertThat(salesPage().quantityOf(id)).hasText(String.valueOf(quantity));
        assertThat(salesPage().customerOf(id)).hasText(customer);
    }

    private SalesPage salesPage() {
        return new SalesPage(ctx.page());
    }

    private long adminSaleId() {
        return data.saleId(data.plant, "ADMIN");
    }

    private long clientSaleId() {
        return data.saleId(data.plant, "CLIENT");
    }
}
