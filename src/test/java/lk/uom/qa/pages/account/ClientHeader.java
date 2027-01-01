package lk.uom.qa.pages.account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ClientHeader {
    private final Locator loginLink;
    private final Locator registerLink;
    private final Locator username;
    private final Locator myPurchasesLink;
    private final Locator logoutButton;

    public ClientHeader(Page page) {
        this.loginLink = page.getByTestId("header-login");
        this.registerLink = page.getByTestId("header-register");
        this.username = page.getByTestId("header-username");
        this.myPurchasesLink = page.getByTestId("header-my-purchases");
        this.logoutButton = page.getByTestId("header-logout");
    }

    public void logout() {
        logoutButton.click();
    }

    public Locator loginLink() {
        return loginLink;
    }

    public Locator registerLink() {
        return registerLink;
    }

    public Locator username() {
        return username;
    }

    public Locator myPurchasesLink() {
        return myPurchasesLink;
    }

    public Locator logoutButton() {
        return logoutButton;
    }
}
