package lk.uom.qa.pages.category;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Admin Category List page (/admin/categories). Finds and clicks things; never asserts. */
public class CategoryListPage {
    private final Page page;
    private final Locator searchBox;
    private final Locator parentFilter;
    private final Locator table;

    public CategoryListPage(Page page) {
        this.page = page;
        this.searchBox = page.getByTestId("category-search");
        this.parentFilter = page.getByTestId("category-parent-filter");
        this.table = page.getByTestId("categories-table");
    }

    public void open() {
        page.navigate("/admin/categories");
    }

    public void search(String text) {
        searchBox.fill(text);
        page.getByTestId("category-search-button").click();
    }

    /** Picks a main category by its id (the option values are ids). The page applies it at once. */
    public void filterByParent(long parentId) {
        parentFilter.selectOption(String.valueOf(parentId));
    }

    public void reset() {
        page.getByTestId("category-reset-button").click();
    }

    public void clickParentHeader() {
        table.locator("th[data-sort='parent'] button").click();
    }

    public void goToNextPage() {
        page.getByTestId("pagination").getByLabel("Next page").click();
    }

    public void clickAddCategory() {
        page.getByTestId("add-category").click();
    }

    public void clickEdit(long categoryId) {
        row(categoryId).locator(".btn-edit").click();
    }

    public void clickDelete(long categoryId) {
        row(categoryId).locator(".btn-delete").click();
    }

    public void confirmDelete() {
        page.getByTestId("confirm-ok").click();
    }

    public Locator searchBox()     { return searchBox; }
    public Locator parentFilter()  { return parentFilter; }
    public Locator table()         { return table; }
    public Locator rows()          { return table.locator("tbody tr[data-id]"); }
    public Locator names()         { return table.locator(".category-name"); }
    public Locator parents()       { return table.locator(".category-parent"); }
    public Locator summary()       { return page.getByTestId("list-summary"); }
    public Locator alert()         { return page.getByTestId("page-alert"); }
    public Locator emptyMessage()  { return page.getByTestId("categories-empty"); }
    public Locator confirmPrompt() { return page.getByTestId("confirm-message"); }

    private Locator row(long categoryId) {
        return table.locator("tbody tr[data-id='" + categoryId + "']");
    }
}
