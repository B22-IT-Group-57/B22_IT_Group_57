package lk.uom.qa.pages.catalog;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Plant Catalog page (/client/plants). Finds and clicks things; never asserts. */
public class PlantCatalogPage {
    private final Page page;
    private final Locator searchBox;
    private final Locator categoryFilter;
    private final Locator searchButton;
    private final Locator grid;
    private final Locator summary;
    private final Locator pagination;

    public PlantCatalogPage(Page page) {
        this.page = page;
        this.searchBox = page.getByTestId("catalog-search");
        this.categoryFilter = page.getByTestId("catalog-category-filter");
        this.searchButton = page.getByTestId("catalog-search-button");
        this.grid = page.getByTestId("plant-grid");
        this.summary = page.getByTestId("list-summary");
        this.pagination = page.getByTestId("pagination");
    }

    public void open() {
        page.navigate("/client/plants");
    }

    public void search(String text) {
        searchBox.fill(text);
        searchButton.click();
    }

    /** Picks a category by its id (the option values are category ids) and applies it. */
    public void filterByCategory(long categoryId) {
        categoryFilter.selectOption(String.valueOf(categoryId));
        searchButton.click();
    }

    public void goToNextPage() {
        pagination.getByLabel("Next page").click();
    }

    public Locator plantCards() {
        return grid.locator(".plant-card");
    }

    public Locator plantNames() {
        return grid.locator(".plant-name");
    }

    public Locator plantCategories() {
        return grid.locator(".plant-category");
    }

    public Locator summary() {
        return summary;
    }

    public Locator card(long plantId) {
        return grid.locator(".plant-card[data-id='" + plantId + "']");
    }

    public Locator stockBadge(long plantId) {
        return card(plantId).locator(".stock-badge");
    }

    public Locator buyButton(long plantId) {
        return card(plantId).locator(".btn-buy");
    }
}
