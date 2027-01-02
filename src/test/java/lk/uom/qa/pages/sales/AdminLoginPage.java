package lk.uom.qa.pages.sales;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class AdminLoginPage {
    private final Locator title;

    public AdminLoginPage(Page page) {
        this.title = page.getByTestId("login-title");
    }

    public Locator title() { return title; }
}
