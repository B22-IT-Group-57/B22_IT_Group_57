package lk.uom.qa.support.plant;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.api.plant.PlantApi;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.category.CategoryData;
import lk.uom.qa.support.category.CategoryData.Category;
import lk.uom.qa.support.common.Payloads;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test data for the admin plant tests (Member 2). Creates plants through the API with unique
 * names, in this scenario's own sub-category, and registers a clean-up for each one.
 * PicoContainer gives every step class the same object inside one scenario.
 */
public class PlantData {
    public record Plant(long id, String name) { }

    private final TestContext ctx;
    private final CategoryData categories;
    private Category mainCategory;
    private Category subCategory;
    private Plant current;
    private final Map<String, Plant> labelled = new HashMap<>();

    public PlantData(TestContext ctx, CategoryData categories) {
        this.ctx = ctx;
        this.categories = categories;
    }

    // ---------- create ----------

    /** A plant in this scenario's own sub-category. It becomes "that plant". */
    public Plant createPlant(String name) {
        return createPlant(name, subCategory());
    }

    /** A plant in the given sub-category, with the price and quantity of the template. */
    public Plant createPlant(String name, Category category) {
        return createPlant(body(name, category));
    }

    /** Creates the plant a feature file calls e.g. "Basil". Its real name is like "M2 Basil xkqtz". */
    public Plant createLabelled(String label, Category category, String price, int quantity) {
        ObjectNode body = body(realName(label), category);
        body.put("price", new BigDecimal(price));
        body.put("quantity", quantity);
        labelled.put(label, createPlant(body));
        return labelled.get(label);
    }

    private Plant createPlant(ObjectNode body) {
        String name = body.path("name").asText();
        ApiResult result = PlantApi.createPlant(ctx.api, ctx.adminToken(), body);
        require(201, result, "could not create plant " + name);
        long id = result.data().path("id").asLong();
        deleteAfterScenario(id);
        current = new Plant(id, name);
        return current;
    }

    public void deleteAfterScenario(long id) {
        ctx.cleanups.add(() -> {
            ApiResult deleted = PlantApi.deletePlant(ctx.api, ctx.adminToken(), id);
            // 404: the scenario has already deleted it
            if (deleted.status() != 200 && deleted.status() != 404) {
                throw new IllegalStateException("Could not delete plant " + id + ": " + deleted.body());
            }
        });
    }

    /** For a plant made on a page, where the id is not known: finds it by its exact name. */
    public void deleteByNameAfterScenario(String name) {
        ctx.cleanups.add(() -> {
            for (JsonNode plant : search(name)) {
                if (plant.path("name").asText().equals(name)) {
                    PlantApi.deletePlant(ctx.api, ctx.adminToken(), plant.path("id").asLong());
                }
            }
        });
    }

    /** A valid request body. Tests change only the field they are about. */
    public ObjectNode body(String name) {
        return body(name, subCategory());
    }

    public ObjectNode body(String name, Category category) {
        ObjectNode body = Payloads.load("plant/plant.json");
        body.put("name", name);
        body.put("categoryId", category.id());
        return body;
    }

    /** This scenario's sub-category, created the first time it is needed. */
    public Category subCategory() {
        if (subCategory == null) {
            mainCategory = categories.createMain(CategoryData.unique("M2"));
            subCategory = categories.createSub(mainCategory, CategoryData.unique("M2S"));
        }
        return subCategory;
    }

    /** The main category above this scenario's sub-category. */
    public Category mainCategory() {
        subCategory();
        return mainCategory;
    }

    // ---------- read ----------

    /** The plant the scenario talks about ("that plant"): the last one created. */
    public Plant current() {
        if (current == null) {
            throw new IllegalStateException("No plant was created in this scenario");
        }
        return current;
    }

    /** The plant created with this label in the feature file. */
    public Plant labelled(String label) {
        Plant plant = labelled.get(label);
        if (plant == null) {
            throw new IllegalStateException("No plant \"" + label + "\" was created in this scenario");
        }
        return plant;
    }

    /** The plant as it is saved now. */
    public JsonNode saved(Plant plant) {
        ApiResult result = PlantApi.getPlant(ctx.api, ctx.adminToken(), plant.id());
        require(200, result, "could not read plant " + plant.name());
        return result.data();
    }

    /** The plant as the plant list API returns it, which includes lowStock. */
    public JsonNode listed(Plant plant) {
        for (JsonNode found : search(plant.name())) {
            if (found.path("id").asLong() == plant.id()) {
                return found;
            }
        }
        throw new IllegalStateException("Plant " + plant.name() + " is not in the plant list");
    }

    public int countAll() {
        ApiResult result = PlantApi.listPlants(ctx.api, ctx.adminToken(), null);
        require(200, result, "could not count the plants");
        return result.data().path("totalElements").asInt();
    }

    /** The first plants of the list in the default order, read as one page (SRS: name, A to Z). */
    public List<JsonNode> firstPlants(int count) {
        ApiResult result = PlantApi.listPlants(ctx.api, ctx.adminToken(), Map.of("size", String.valueOf(count)));
        require(200, result, "could not read the plants");
        List<JsonNode> plants = new ArrayList<>();
        result.data().path("content").forEach(plants::add);
        return plants;
    }

    private JsonNode search(String name) {
        ApiResult result = PlantApi.listPlants(ctx.api, ctx.adminToken(), Map.of("search", name, "size", "100"));
        require(200, result, "could not search for plant " + name);
        return result.data().path("content");
    }

    public boolean plantExists(String name) {
        for (JsonNode plant : search(name)) {
            if (plant.path("name").asText().equals(name)) {
                return true;
            }
        }
        return false;
    }

    // ---------- helpers ----------

    /** "M2 " + label + 7 random letters. Plant names must be 3 to 25 characters. */
    public static String unique(String label) {
        return "M2 " + label + " " + CategoryData.randomLetters(7);
    }

    /** The unique name used for a label. Searching for this scenario's letters finds only its plants. */
    public String realName(String label) {
        return "M2 " + label + " " + categories.scenarioLetters();
    }

    private static void require(int status, ApiResult result, String problem) {
        if (result.status() != status) {
            throw new IllegalStateException("Precondition failed: " + problem + ". "
                    + result.status() + " " + result.body());
        }
    }
}
