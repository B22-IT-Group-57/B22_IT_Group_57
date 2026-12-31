package lk.uom.qa.pages.catalog;

import com.microsoft.playwright.Page;

/** Client Login page, as reached from the catalog's Buy button. Never asserts. */
public class ClientLoginPage {
    private final Page page;

    public ClientLoginPage(Page page) {
        this.page = page;
    }

    public void logIn(String username, String password) {
        page.getByTestId("login-username").fill(username);
        page.getByTestId("login-password").fill(password);
        page.getByTestId("login-submit").click();
    }
}
