package lk.uom.qa.pages.catalog;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Plant Details page (/client/plants/{id}). Never asserts. */
public class PlantDetailsPage {
    private final Page page;

    public PlantDetailsPage(Page page) {
        this.page = page;
    }

    public void open(long plantId) {
        page.navigate("/client/plants/" + plantId);
    }

    public Locator name()            { return page.getByTestId("plant-name"); }
    public Locator category()        { return page.getByTestId("plant-category"); }
    public Locator price()           { return page.getByTestId("plant-price"); }
    public Locator stockBadge()      { return page.getByTestId("stock-badge"); }
    public Locator buyButton()       { return page.getByTestId("buy-button"); }
    public Locator notFoundMessage() { return page.getByTestId("not-found-message"); }
}
