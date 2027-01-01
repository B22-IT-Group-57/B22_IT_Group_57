package lk.uom.qa.pages.catalog;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Buy Plant page (/client/plants/{id}/buy, Client only). Never asserts. */
public class BuyPlantPage {
    private final Page page;
    private final Locator quantity;
    private final Locator confirm;

    public BuyPlantPage(Page page) {
        this.page = page;
        this.quantity = page.getByTestId("buy-quantity");
        this.confirm = page.getByTestId("confirm-purchase");
    }

    public void open(long plantId) {
        page.navigate("/client/plants/" + plantId + "/buy");
    }

    /** Clears the box and types the quantity like a user would (fires input events). */
    public void enterQuantity(String value) {
        quantity.fill("");
        quantity.pressSequentially(value);
    }

    public void confirm() {
        confirm.click();
    }

    public Locator plantName()          { return page.getByTestId("buy-plant-name"); }
    public Locator availableStock()     { return page.getByTestId("buy-available-stock"); }
    public Locator totalPrice()         { return page.getByTestId("buy-total-price"); }
    public Locator quantityError()      { return page.getByTestId("buy-quantity-error"); }
    public Locator confirmButton()      { return confirm; }
    public Locator outOfStockMessage()  { return page.getByTestId("out-of-stock-message"); }
}
