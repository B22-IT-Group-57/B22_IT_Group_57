package lk.uom.qa.pages.catalog;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class PlantCatalogPage {

    private final Page page;

    public PlantCatalogPage(Page page){
        this.page = page;
    }

    public void open(){
        page.navigate("client/plants");
    }

    public void search(String text){
        page.getByTestId("catalog-search").fill(text);
        page.getByTestId("catalog-search-button").click();
    }

    public Locator plantNames() {
        return page.getByTestId("plant-grid").locator(".plant-name");
    }
}
