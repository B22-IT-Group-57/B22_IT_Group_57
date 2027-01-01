package lk.uom.qa.pages.category;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Add Category and Edit Category pages (the same form). Never asserts. */
public class CategoryFormPage {
    private final Page page;
    private final Locator name;
    private final Locator parent;

    public CategoryFormPage(Page page) {
        this.page = page;
        this.name = page.getByTestId("category-name");
        this.parent = page.getByTestId("category-parent");
    }

    public void openAdd() {
        page.navigate("/admin/categories/add");
    }

    public void openEdit(long categoryId) {
        page.navigate("/admin/categories/edit/" + categoryId);
    }

    public void enterName(String text) {
        name.fill(text);
    }

    public void selectParent(long parentId) {
        parent.selectOption(String.valueOf(parentId));
    }

    public void save() {
        page.getByTestId("category-save").click();
    }

    public Locator form()            { return page.getByTestId("category-form"); }
    public Locator name()            { return name; }
    public Locator nameError()       { return page.getByTestId("category-name-error"); }
    public Locator parentOptions()   { return parent.locator("option"); }
    public Locator notFoundMessage() { return page.getByTestId("category-not-found"); }
}
