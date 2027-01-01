package lk.uom.qa.pages.sales;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class SellPlantPage {
    private final Page page;
    private final Locator plantDropdown;
    private final Locator plantError;
    private final Locator quantity;
    private final Locator quantityError;
    private final Locator summaryLine;
    private final Locator sellButton;
    private final Locator cancelButton;
    private final Locator salesBreadcrumb;

    public SellPlantPage(Page page) {
        this.page = page;
        this.plantDropdown = page.getByTestId("sell-plant-select");
        this.plantError = page.getByTestId("sell-plant-error");
        this.quantity = page.getByTestId("sell-quantity");
        this.quantityError = page.getByTestId("sell-quantity-error");
        this.summaryLine = page.getByTestId("sale-summary");
        this.sellButton = page.getByTestId("sell-submit");
        this.cancelButton = page.getByTestId("sell-cancel");
        this.salesBreadcrumb = page.locator("nav[aria-label='breadcrumb'] a[href='/admin/sales']");
    }

    public void open() {
        page.navigate("/admin/sales/new");
    }

    public void choosePlant(long plantId) {
        plantDropdown.selectOption(String.valueOf(plantId));
    }

    public void enterQuantity(int value) {
        quantity.fill(String.valueOf(value));
    }

    public void clickSell() {
        sellButton.click();
    }

    public Locator plantDropdown()       { return plantDropdown; }
    public Locator plantOptions()        { return plantDropdown.locator("option"); }
    public Locator plantOption(long id)  { return plantDropdown.locator("option[value='" + id + "']"); }
    public Locator plantError()          { return plantError; }
    public Locator quantity()            { return quantity; }
    public Locator quantityError()       { return quantityError; }
    public Locator summaryLine()         { return summaryLine; }
    public Locator sellButton()          { return sellButton; }
    public Locator cancelButton()        { return cancelButton; }
    public Locator salesBreadcrumb()     { return salesBreadcrumb; }
}
