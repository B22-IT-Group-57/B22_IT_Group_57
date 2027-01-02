package lk.uom.qa.pages.plant;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Add Plant and Edit Plant pages (the same form). Never asserts. */
public class PlantFormPage {
    private final Page page;
    private final Locator name;
    private final Locator category;
    private final Locator price;
    private final Locator quantity;
    private final Locator saveButton;
    private final Locator cancelButton;

    public PlantFormPage(Page page) {
        this.page = page;
        this.name = page.getByTestId("plant-name");
        this.category = page.getByTestId("plant-category");
        this.price = page.getByTestId("plant-price");
        this.quantity = page.getByTestId("plant-quantity");
        this.saveButton = page.getByTestId("plant-save");
        this.cancelButton = page.getByTestId("plant-cancel");
    }

    public void openAdd() {
        page.navigate("/admin/plants/add");
    }

    public void openEdit(long plantId) {
        page.navigate("/admin/plants/edit/" + plantId);
    }

    public void fill(String plantName, long categoryId, String plantPrice, String plantQuantity) {
        name.fill(plantName);
        category.selectOption(String.valueOf(categoryId));
        price.fill(plantPrice);
        quantity.fill(plantQuantity);
    }

    public void enterPrice(String text) {
        price.fill(text);
    }

    public void save() {
        saveButton.click();
    }

    public void cancel() {
        cancelButton.click();
    }

    public Locator form()            { return page.getByTestId("plant-form"); }
    public Locator name()            { return name; }
    public Locator category()        { return category; }
    public Locator categoryOptions() { return category.locator("option"); }
    public Locator price()           { return price; }
    public Locator quantity()        { return quantity; }
    public Locator nameError()       { return page.getByTestId("plant-name-error"); }
    public Locator categoryError()   { return page.getByTestId("plant-category-error"); }
    public Locator priceError()      { return page.getByTestId("plant-price-error"); }
    public Locator quantityError()   { return page.getByTestId("plant-quantity-error"); }
    public Locator notFoundMessage() { return page.getByTestId("plant-not-found"); }
}
