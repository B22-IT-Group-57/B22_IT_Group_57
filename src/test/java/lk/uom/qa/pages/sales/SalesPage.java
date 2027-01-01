package lk.uom.qa.pages.sales;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.SelectOption;

import java.util.ArrayList;
import java.util.List;

public class SalesPage {
    private static final String NO_SALES = """
            {"success": true, "message": "Sales retrieved successfully",
             "data": {"content": [], "page": 1, "size": 10, "totalElements": 0, "totalPages": 0,
                      "first": true, "last": true}}""";

    private final Page page;
    private final Locator title;
    private final Locator alert;
    private final Locator sellPlantButton;
    private final Locator searchBox;
    private final Locator customerType;
    private final Locator soldFrom;
    private final Locator soldTo;
    private final Locator soldToError;
    private final Locator searchButton;
    private final Locator table;
    private final Locator saleRows;
    private final Locator confirmMessage;
    private final Locator confirmDeleteButton;

    public SalesPage(Page page) {
        this.page = page;
        this.title = page.getByTestId("page-title");
        this.alert = page.getByTestId("page-alert");
        this.sellPlantButton = page.getByTestId("sell-plant");
        this.searchBox = page.getByTestId("sale-search");
        this.customerType = page.getByTestId("sale-customer-type");
        this.soldFrom = page.getByTestId("sale-sold-from");
        this.soldTo = page.getByTestId("sale-sold-to");
        this.soldToError = page.getByTestId("sale-sold-to-error");
        this.searchButton = page.getByTestId("sale-search-button");
        this.table = page.getByTestId("sales-table");
        this.saleRows = table.locator("tbody tr[data-id]");
        this.confirmMessage = page.getByTestId("confirm-message");
        this.confirmDeleteButton = page.getByTestId("confirm-ok");
    }

    public void open() {
        page.navigate("/admin/sales");
    }

    public void openWithSoldFrom(String date) {
        page.navigate("/admin/sales?soldFrom=" + date);
    }

    // The browser receives an empty sales list. Nothing is deleted in the app
    public void simulateNoSales() {
        page.route(url -> url.contains("/api/admin/sales"), route -> route.fulfill(
                new Route.FulfillOptions().setStatus(200).setContentType("application/json").setBody(NO_SALES)));
    }

    public void search(String text) {
        searchBox.fill(text);
        searchButton.click();
    }

    public void chooseCustomerType(String label) {
        customerType.selectOption(new SelectOption().setLabel(label));
    }

    public void filterByDates(String from, String to) {
        soldFrom.fill(from);
        soldTo.fill(to);
        searchButton.click();
    }

    public void clickTotalPriceHeader() {
        table.locator("th[data-sort='totalPrice'] button").click();
    }

    public void clickSellPlant() {
        sellPlantButton.click();
    }

    public void clickDelete(long saleId) {
        saleRow(saleId).locator(".btn-delete").click();
    }

    public void confirmDelete() {
        confirmDeleteButton.click();
    }

    public Locator title()               { return title; }
    public Locator alert()               { return alert; }
    public Locator sellPlantButton()     { return sellPlantButton; }
    public Locator selectedCustomerType() { return customerType.locator("option:checked"); }
    public Locator soldToError()         { return soldToError; }
    public Locator confirmMessage()      { return confirmMessage; }
    public Locator columnHeaders()       { return table.locator("thead th"); }
    public Locator saleRows()            { return saleRows; }
    public Locator deleteButtons()       { return saleRows.locator(".btn-delete"); }
    public Locator plantNames()          { return saleRows.locator(".sale-plant"); }
    public Locator totalPrices()         { return saleRows.locator(".sale-total"); }
    public Locator soldDates()           { return saleRows.locator(".sale-date"); }
    public Locator customers()           { return saleRows.locator(".sale-customer"); }

    public Locator saleRow(long saleId)  { return table.locator("tbody tr[data-id='" + saleId + "']"); }
    public Locator quantityOf(long saleId) { return saleRow(saleId).locator(".sale-quantity"); }
    public Locator customerOf(long saleId) { return saleRow(saleId).locator(".sale-customer"); }
    public Locator adminBadgeOf(long saleId) { return saleRow(saleId).locator(".sale-customer .badge"); }

    public Locator text(String text) {
        return page.locator("main").getByText(text);
    }

    // IDs of the listed sales, top to bottom
    public List<String> listedSaleIds() {
        return attributes(saleRows, "data-id");
    }

    // The exact UTC sold times that the page keeps in each date's tooltip
    public List<String> soldDatesUtc() {
        return attributes(soldDates(), "title");
    }

    private static List<String> attributes(Locator elements, String name) {
        elements.first().waitFor();
        List<String> values = new ArrayList<>();
        elements.all().forEach(element -> values.add(element.getAttribute(name)));
        return values;
    }
}
