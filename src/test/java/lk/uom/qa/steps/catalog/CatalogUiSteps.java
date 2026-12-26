package lk.uom.qa.steps.catalog;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.pages.catalog.PlantCatalogPage;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CatalogUiSteps {
    private final TestContext ctx;

    public CatalogUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("a guest searches for that plant on the catalog page")
    public void searchOnPage() {
        PlantCatalogPage catalog = new PlantCatalogPage(ctx.page());
        catalog.open();
        catalog.search((String) ctx.data.get("plantName"));
    }

    @Then("only that plant is shown")
    public void onlyThatPlantShown() {
        String name = (String) ctx.data.get("plantName");
        // waits until the list holds exactly this one name
        assertThat(new PlantCatalogPage(ctx.page()).plantNames())
                .hasText(new String[] {name});
    }
}