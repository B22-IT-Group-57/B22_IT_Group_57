package lk.uom.qa.support.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lk.uom.qa.api.catalog.CatalogApi;
import lk.uom.qa.api.catalog.CatalogSetupApi;
import lk.uom.qa.api.catalog.PurchaseApi;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.common.AuthApi;
import lk.uom.qa.config.Config;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.common.Payloads;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Test data for the catalog and purchase tests (Member 6).
 * Creates everything a scenario needs through the API, with unique names, and registers a
 * clean-up for each item, so every scenario starts from its own data and leaves nothing behind.
 * One instance per scenario: PicoContainer passes the same object to every step class.
 */
public class CatalogData {
    /** A short number that changes every run, so names never clash with an earlier run. */
    private static final String RUN = String.format("%04d", (System.currentTimeMillis() / 1000) % 10_000);
    private static final AtomicInteger COUNTER = new AtomicInteger();

    public record Category(long id, String name) { }

    public record Plant(long id, String name, double price, int stock, long categoryId, String categoryPath) { }

    private final TestContext ctx;
    private Category defaultMain;
    private Category defaultSub;
    private Plant current;
    private JsonNode lastPurchase;
    private final List<Plant> created = new ArrayList<>();

    public CatalogData(TestContext ctx) {
        this.ctx = ctx;
    }

    // ---------- tokens ----------

    /** The Admin token, logging in through the API the first time it is needed. */
    public String adminToken() {
        if (ctx.adminToken == null) {
            ctx.adminToken = AuthApi.adminLogin(ctx.api, Config.adminUsername(), Config.adminPassword())
                    .path("token").asText();
        }
        return ctx.adminToken;
    }

    // ---------- categories ----------

    /** A new main category, deleted after the scenario. Names are 3 to 10 characters. */
    public Category createMainCategory() {
        return createCategory(unique("M6M"), null);
    }

    /** A new sub-category under the given main category, deleted after the scenario. */
    public Category createSubCategory(Category main) {
        return createCategory(unique("M6S"), main.id());
    }

    private Category createCategory(String name, Long parentId) {
        ObjectNode body = Payloads.load("catalog/category.json");
        body.put("name", name);
        if (parentId != null) {
            body.put("parentId", parentId);
        }
        ApiResult result = CatalogSetupApi.createCategory(ctx.api, adminToken(), body);
        require(result.status() == 201, "could not create category " + name, result);

        Category category = new Category(result.data().path("id").asLong(), name);
        ctx.cleanups.add(() -> CatalogSetupApi.deleteCategory(ctx.api, adminToken(), category.id()));
        return category;
    }

    // ---------- plants ----------

    /** A plant in this scenario's own sub-category (created the first time it is needed). */
    public Plant createPlant(String label, int stock, double price) {
        if (defaultSub == null) {
            defaultMain = createMainCategory();
            defaultSub = createSubCategory(defaultMain);
        }
        return createPlant(label, stock, price, defaultMain, defaultSub);
    }

    /**
     * A plant in the given sub-category. Its name is "M6 " + label + a unique 7-digit number (max 25
     * characters). After the scenario, its sales are deleted first (a plant with sales can't be
     * deleted), then the plant.
     */
    public Plant createPlant(String label, int stock, double price, Category main, Category sub) {
        String name = "M6 " + label + " " + RUN + next();
        ObjectNode body = Payloads.load("catalog/plant.json");
        body.put("name", name);
        body.put("categoryId", sub.id());
        body.put("price", price);
        body.put("quantity", stock);

        ApiResult result = CatalogSetupApi.createPlant(ctx.api, adminToken(), body);
        require(result.status() == 201, "could not create plant " + name, result);

        Plant plant = new Plant(result.data().path("id").asLong(), name, price, stock, sub.id(),
                main.name() + " > " + sub.name());
        ctx.cleanups.add(() -> {
            deleteSalesOf(plant);
            CatalogSetupApi.deletePlant(ctx.api, adminToken(), plant.id());
        });
        created.add(plant);
        current = plant;
        return plant;
    }

    /** The plant the scenario talks about ("that plant"): the last one created. */
    public Plant current() {
        if (current == null) {
            throw new IllegalStateException("No plant was created in this scenario");
        }
        return current;
    }

    public List<Plant> createdPlants() {
        return created;
    }

    /** The plant's real stock, read by the Admin (not shown to Clients for stock 5 or more). */
    public int stockOf(Plant plant) {
        ApiResult result = CatalogSetupApi.getPlant(ctx.api, adminToken(), plant.id());
        require(result.status() == 200, "could not read plant " + plant.name(), result);
        return result.data().path("quantity").asInt();
    }

    /** Changes only the stock of the plant, as the Admin would on the Edit Plant page. */
    public void setStock(Plant plant, int stock) {
        ObjectNode body = Payloads.load("catalog/plant.json");
        body.put("name", plant.name());
        body.put("categoryId", plant.categoryId());
        body.put("price", plant.price());
        body.put("quantity", stock);
        ApiResult result = CatalogSetupApi.updatePlant(ctx.api, adminToken(), plant.id(), body);
        require(result.status() == 200, "could not change the stock of " + plant.name(), result);
    }

    /** Number of plants in the whole catalog. */
    public int catalogSize() {
        return CatalogApi.plants(ctx.api, Map.of("size", "1"))
                .data().path("totalElements").asInt();
    }

    // ---------- purchases ----------

    /** A purchase made through the API (a precondition, not the thing under test). */
    public JsonNode buy(String clientToken, Plant plant, int quantity) {
        ObjectNode body = Payloads.load("catalog/purchase.json");
        body.put("plantId", plant.id());
        body.put("quantity", quantity);
        ApiResult result = PurchaseApi.purchase(ctx.api, clientToken, body);
        require(result.status() == 201, "could not buy " + plant.name(), result);
        lastPurchase = result.data();
        return lastPurchase;
    }

    public void rememberPurchase(JsonNode purchase) {
        lastPurchase = purchase;
    }

    /** The latest purchase made in this scenario. */
    public JsonNode lastPurchase() {
        if (lastPurchase == null) {
            throw new IllegalStateException("No purchase was made in this scenario");
        }
        return lastPurchase;
    }

    /** Deletes every sale of the plant (Admin), so the plant itself can be deleted. */
    private void deleteSalesOf(Plant plant) {
        ApiResult sales = CatalogSetupApi.sales(ctx.api, adminToken(), Map.of("size", "100"));
        for (JsonNode sale : sales.data().path("content")) {
            if (sale.path("plantId").asLong() == plant.id()) {
                CatalogSetupApi.deleteSale(ctx.api, adminToken(), sale.path("id").asLong());
            }
        }
    }

    // ---------- a second client ----------

    /**
     * Registers a brand-new Client account and logs it in. Returns the login data
     * (token, expiresAt, user). The app cannot delete users, so the account stays.
     */
    public JsonNode newClient() {
        String username = unique("m6c");
        String password = "Pw" + RUN + "xY9";

        ObjectNode body = Payloads.load("catalog/register.json");
        body.put("username", username);
        body.put("email", username + "@test.lk");
        body.put("password", password);
        body.put("confirmPassword", password);

        ApiResult result = CatalogSetupApi.registerClient(ctx.api, body);
        require(result.status() == 201, "could not register client " + username, result);
        return AuthApi.clientLogin(ctx.api, username, password);
    }

    // ---------- helpers ----------

    /** prefix + run number + counter, e.g. "M6M4821003" (10 characters for a category). */
    public static String unique(String prefix) {
        return prefix + RUN + next();
    }

    /** 3 digits, so one name is never the start of another ("…001" vs "…0011"). */
    private static String next() {
        return String.format("%03d", COUNTER.incrementAndGet() % 1000);
    }

    private static void require(boolean ok, String what, ApiResult result) {
        if (!ok) {
            throw new IllegalStateException("Precondition failed: " + what + ". "
                    + result.status() + " " + result.body());
        }
    }
}
