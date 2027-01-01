package lk.uom.qa.pages.account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class RegistrationPage {
    private final Page page;
    private final Locator form;
    private final Locator registerButton;

    public RegistrationPage(Page page) {
        this.page = page;
        this.form = page.getByTestId("register-form");
        this.registerButton = page.getByTestId("register-submit");
    }

    public void open() {
        page.navigate("/client/register");
    }

    public void fill(String label, String value) {
        field(label).fill(value);
    }

    public void submit() {
        registerButton.click();
    }

    public Locator form() {
        return form;
    }

    public Locator field(String label) {
        return page.getByTestId(testId(label));
    }

    public Locator error(String label) {
        return page.getByTestId(testId(label) + "-error");
    }

    private static String testId(String label) {
        return "register-" + label.toLowerCase().replace(' ', '-');
    }
}
