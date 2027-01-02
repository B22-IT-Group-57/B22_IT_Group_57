package lk.uom.qa.pages.users;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The confirmation pop-up shown before a user is deactivated. Finds and clicks things; never asserts. */
public class ConfirmDialog {
    private final Page page;

    public ConfirmDialog(Page page) {
        this.page = page;
    }

    public Locator dialog() {
        return page.getByTestId("confirm-dialog");
    }

    public Locator title() {
        return dialog().locator("#confirm-title");
    }

    public Locator message() {
        return page.getByTestId("confirm-message");
    }

    public Locator confirmButton() {
        return page.getByTestId("confirm-ok");
    }

    public Locator cancelButton() {
        return page.getByTestId("confirm-cancel");
    }
}
