package lk.uom.qa.pages.catalog;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** My Purchases page (/client/purchases, Client only). Never asserts. */
public class MyPurchasesPage {
    private final Page page;

    public MyPurchasesPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate("/client/purchases");
    }

    public Locator alert()        { return page.getByTestId("page-alert"); }
    public Locator emptyMessage() { return page.getByTestId("purchases-empty"); }
    public Locator table()        { return page.getByTestId("purchases-table"); }

    public Locator row(long purchaseId) {
        return table().locator("tbody tr[data-id='" + purchaseId + "']");
    }

    public Locator plantName(long purchaseId)  { return row(purchaseId).locator(".purchase-plant"); }
    public Locator quantity(long purchaseId)   { return row(purchaseId).locator(".purchase-quantity"); }
    public Locator unitPrice(long purchaseId)  { return row(purchaseId).locator(".purchase-unit-price"); }
    public Locator total(long purchaseId)      { return row(purchaseId).locator(".purchase-total"); }
    public Locator date(long purchaseId)       { return row(purchaseId).locator(".purchase-date"); }
}
