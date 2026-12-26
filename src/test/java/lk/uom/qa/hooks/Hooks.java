package lk.uom.qa.hooks;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;

public class Hooks {
    // static = shared by all scenarios, because starting a browser is slow
    private static Playwright playwright;
    private static Browser browser;

    private final TestContext ctx;

    public Hooks(TestContext ctx) {
        this.ctx = ctx;
    }

    @Before(order = 0)   // lower numbers run first
    public void openApi() {
        if (playwright == null) {
            playwright = Playwright.create();
        }
        ctx.api = playwright.request().newContext(
                new APIRequest.NewContextOptions().setBaseURL(Config.baseUrl()));
    }

    @Before(value = "@ui", order = 1)
    public void openPage() {
        if (browser == null) {
            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(Config.headless()));
        }
        ctx.browserContext = browser.newContext(new Browser.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setViewportSize(1280, 800));
        ctx.page = ctx.browserContext.newPage();
        ctx.page.setDefaultTimeout(Config.timeoutMs());
    }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed() && ctx.page != null) {
            byte[] image = ctx.page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
            scenario.attach(image, "image/png", "screenshot");
        }

        // newest first, so a plant is deleted before the category it belongs to
        for (int i = ctx.cleanups.size() - 1; i >= 0; i--) {
            try {
                ctx.cleanups.get(i).run();
            } catch (RuntimeException e) {
                scenario.log("Cleanup failed: " + e.getMessage());
            }
        }

        if (ctx.browserContext != null) {
            ctx.browserContext.close();
        }
        if (ctx.api != null) {
            ctx.api.dispose();
        }
    }

    @AfterAll
    public static void shutDown() {
        if (playwright != null) {
            playwright.close();   // also closes the browser
            playwright = null;
            browser = null;
        }
    }
}