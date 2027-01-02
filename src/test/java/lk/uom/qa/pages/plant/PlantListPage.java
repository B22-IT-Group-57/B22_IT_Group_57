package lk.uom.qa.pages.plant;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Admin Plant List page (/admin/plants). Finds and clicks things; never asserts. */
public class PlantListPage {
    private final Page page;
    private final Locator searchBox;
    private final Locator searchButton;
    private final Locator categoryFilter;
    private final Locator table;
    private final Locator addButton;

    public PlantListPage(Page page) {
        this.page = page;
        this.searchBox = page.getByTestId("plant-search");
        this.searchButton = page.getByTestId("plant-search-button");
        this.categoryFilter = page.getByTestId("plant-category-filter");
        this.table = page.getByTestId("plants-table");
        this.addButton = page.getByTestId("add-plant");
    }

    public void open() {
        page.navigate("/admin/plants");
    }

    public void search(String text) {
        searchBox.fill(text);
        searchButton.click();
    }

    /** Picks a category by its id (the option values are ids). The page applies it at once. */
    public void filterByCategory(long categoryId) {
        categoryFilter.selectOption(String.valueOf(categoryId));
    }

    public void clickPriceHeader() {
        table.locator("th[data-sort='price'] button").click();
    }

    public void goToNextPage() {
        page.getByTestId("pagination").getByLabel("Next page").click();
    }

    public void clickAddPlant() {
        addButton.click();
    }

    public void clickEdit(long plantId) {
        row(plantId).locator(".btn-edit").click();
    }

    public Locator table()                 { return table; }
    public Locator rows()                  { return table.locator("tbody tr[data-id]"); }
    public Locator names()                 { return table.locator(".plant-name"); }
    public Locator categories()            { return table.locator(".category-sub"); }
    public Locator prices()                { return table.locator(".plant-price"); }
    public Locator quantities()            { return table.locator(".quantity-value"); }
    public Locator quantity(long plantId)  { return row(plantId).locator(".quantity-value"); }
    public Locator lowBadge(long plantId)  { return row(plantId).locator(".badge-low"); }
    public Locator namesWithLowBadge() {
        return rows().filter(new Locator.FilterOptions().setHas(page.locator(".badge-low"))).locator(".plant-name");
    }
    public Locator summary()               { return page.getByTestId("list-summary"); }
    public Locator alert()                 { return page.getByTestId("page-alert"); }
    public Locator emptyMessage()          { return page.getByTestId("plants-empty"); }

    private Locator row(long plantId) {
        return table.locator("tbody tr[data-id='" + plantId + "']");
    }
}
