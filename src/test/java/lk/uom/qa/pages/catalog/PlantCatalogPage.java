package lk.uom.qa.pages.catalog;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class PlantCatalogPage {
    private final Page page;
    private final Locator searchBox;
    private final Locator searchButton;
    private final Locator plantNames;

    public PlantCatalogPage(Page page) {
        this.page = page;
        this.searchBox = page.getByTestId("catalog-search");
        this.searchButton = page.getByTestId("catalog-search-button");
        this.plantNames = page.getByTestId("plant-grid").locator(".plant-name");
    }

    public void open() {
        page.navigate("/client/plants");
    }

    public void search(String text) {
        searchBox.fill(text);
        searchButton.click();
    }

    public Locator plantNames() {
        return plantNames;
    }
}
