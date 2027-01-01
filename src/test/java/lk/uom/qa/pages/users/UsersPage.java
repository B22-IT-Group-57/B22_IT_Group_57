package lk.uom.qa.pages.users;

import com.microsoft.playwright.Page;

/** Admin User Management page (/admin/users). Finds and clicks things; never asserts. */
public class UsersPage {
    private final Page page;

    public UsersPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate("/admin/users");
    }
}
