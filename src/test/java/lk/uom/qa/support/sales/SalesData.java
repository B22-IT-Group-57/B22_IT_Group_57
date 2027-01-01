package lk.uom.qa.support.sales;

import com.fasterxml.jackson.databind.JsonNode;
import lk.uom.qa.api.catalog.CatalogApi;
import lk.uom.qa.api.catalog.PurchaseApi;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.plant.PlantApi;
import lk.uom.qa.api.sales.SalesApi;
import lk.uom.qa.context.TestContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SalesData {
    private final TestContext ctx;

    public TestPlant plant;        // plant in the feature files
    public TestPlant otherPlant;   // another plant
    public long recordedSales;     // number of sales before the action

    public SalesData(TestContext ctx) {
        this.ctx = ctx;
    }

    // unique each run
    public static String uniqueCode() {
        return String.valueOf(System.currentTimeMillis() % 1_000_000);
    }

    public TestPlant createPlant(String price, int stock) {
        return createPlant("M3 Plant " + uniqueCode(), price, stock);
    }

    // plant names must be 3 to 25 characters
    public TestPlant createPlant(String name, String price, int stock) {
        ApiResult created = PlantApi.createPlant(ctx.api, ctx.adminToken(), Map.of(
                "name", name,
                "categoryId", anySubCategoryId(),
                "price", new BigDecimal(price),
                "quantity", stock));
        expect(201, created, "create plant " + name);

        TestPlant newPlant = new TestPlant(created.data().path("id").asLong(), name);
        ctx.cleanups.add(() -> remove(newPlant));
        return newPlant;
    }

    public void sellAsAdmin(TestPlant sold, int quantity) {
        expect(201, SalesApi.sell(ctx.api, ctx.adminToken(), saleBody(sold, quantity)), "admin sale");
    }

    public void buyAsClient(TestPlant bought, int quantity) {
        expect(201, PurchaseApi.purchase(ctx.api, ctx.clientToken(), saleBody(bought, quantity)),
                "client purchase");
    }

    public static Map<String, Object> saleBody(TestPlant plant, int quantity) {
        return Map.of("plantId", plant.id(), "quantity", quantity);
    }

    // Every sale of one plant, newest first
    public List<JsonNode> salesOf(TestPlant plant) {
        ApiResult result = SalesApi.listSales(ctx.api, ctx.adminToken(),
                Map.of("search", plant.name(), "size", "100"));
        expect(200, result, "list sales");

        List<JsonNode> sales = new ArrayList<>();
        for (JsonNode sale : result.data().path("content")) {
            if (sale.path("plantId").asLong() == plant.id()) {
                sales.add(sale);
            }
        }
        return sales;
    }

    // The ID of the plant's only sale of this type ("ADMIN" or "CLIENT")
    public long saleId(TestPlant plant, String customerType) {
        List<JsonNode> matches = salesOf(plant).stream()
                .filter(sale -> customerType.equals(sale.path("customerType").asText()))
                .toList();
        if (matches.size() != 1) {
            throw new IllegalStateException("Expected one " + customerType + " sale but found " + matches);
        }
        return matches.get(0).path("id").asLong();
    }

    public long countAllSales() {
        ApiResult result = SalesApi.listSales(ctx.api, ctx.adminToken(), null);
        expect(200, result, "count sales");
        return result.data().path("totalElements").asLong();
    }

    // Deletes only this plant and its own sales
    private void remove(TestPlant plant) {
        for (JsonNode sale : salesOf(plant)) {
            expect(200, SalesApi.deleteSale(ctx.api, ctx.adminToken(), sale.path("id").asLong()),
                    "delete sale of " + plant.name());
        }
        ApiResult deleted = PlantApi.deletePlant(ctx.api, ctx.adminToken(), plant.id());
        if (deleted.status() != 404) {   // 404 = the scenario already deleted it
            expect(200, deleted, "delete plant " + plant.name());
        }
    }

    private long anySubCategoryId() {
        for (JsonNode main : CatalogApi.categories(ctx.api).data()) {
            for (JsonNode sub : main.path("subCategories")) {
                return sub.path("id").asLong();
            }
        }
        throw new IllegalStateException("The app has no sub-category to put a plant in");
    }

    private static void expect(int status, ApiResult result, String action) {
        if (result.status() != status) {
            throw new IllegalStateException(
                    "Could not " + action + ": " + result.status() + " " + result.body());
        }
    }
}
