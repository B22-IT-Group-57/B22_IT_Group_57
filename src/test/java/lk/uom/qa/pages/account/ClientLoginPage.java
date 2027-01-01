package lk.uom.qa.pages.account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ClientLoginPage {
    private final Page page;
    private final Locator username;
    private final Locator password;
    private final Locator loginButton;
    private final Locator message;

    public ClientLoginPage(Page page) {
        this.page = page;
        this.username = page.getByTestId("login-username");
        this.password = page.getByTestId("login-password");
        this.loginButton = page.getByTestId("login-submit");
        this.message = page.getByTestId("login-alert").locator(".alert-text");
    }

    public void open() {
        page.navigate("/client/login");
    }

    public void login(String user, String pass) {
        username.fill(user);
        password.fill(pass);
        loginButton.click();
    }

    public Locator message() {
        return message;
    }
}
