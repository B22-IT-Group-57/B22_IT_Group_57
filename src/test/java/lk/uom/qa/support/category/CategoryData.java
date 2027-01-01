package lk.uom.qa.support.category;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lk.uom.qa.api.category.CategoryApi;
import lk.uom.qa.api.common.ApiResult;
import lk.uom.qa.context.TestContext;
import lk.uom.qa.support.common.Payloads;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Test data for the category tests (Member 1). Creates categories through the API with
 * unique names and registers a clean-up for each one.
 * PicoContainer gives every step class the same object inside one scenario.
 */
public class CategoryData {
    private static final int PAGE_SIZE = 100;   // the largest size the API accepts

    public record Category(long id, String name) { }

    private final TestContext ctx;
    /** Random letters shared by all the labelled categories of one scenario. */
    private final String scenarioLetters = randomLetters(5);
    private final Map<String, Category> labelled = new HashMap<>();
    private Category current;

    public CategoryData(TestContext ctx) {
        this.ctx = ctx;
    }

    // ---------- create ----------

    /** Creates a main category. It becomes "that category" for the next steps. */
    public Category createMain(String name) {
        current = create(name, null);
        return current;
    }

    /** Creates a sub-category. "That category" does not change. */
    public Category createSub(Category parent, String name) {
        return create(name, parent.id());
    }

    /** Creates the category a feature file calls e.g. "Garden". Its real name is like "Garxkqtz". */
    public Category createLabelledMain(String label) {
        labelled.put(label, createMain(realName(label)));
        return labelled.get(label);
    }

    public Category createLabelledSub(String label, String parentLabel) {
        labelled.put(label, createSub(labelled(parentLabel), realName(label)));
        return labelled.get(label);
    }

    private Category create(String name, Long parentId) {
        ApiResult result = CategoryApi.createCategory(ctx.api, ctx.adminToken(), body(name, parentId));
        if (result.status() != 201) {
            throw new IllegalStateException("Precondition failed: could not create category " + name
                    + ". " + result.status() + " " + result.body());
        }
        long id = result.data().path("id").asLong();
        deleteAfterScenario(id);
        return new Category(id, name);
    }

    /** Clean-ups run newest first, so sub-categories go before their main category. */
    public void deleteAfterScenario(long id) {
        ctx.cleanups.add(() -> {
            ApiResult deleted = CategoryApi.deleteCategory(ctx.api, ctx.adminToken(), id);
            // 404: the scenario has already deleted it
            if (deleted.status() != 200 && deleted.status() != 404) {
                throw new IllegalStateException("Could not delete category " + id + ": " + deleted.body());
            }
        });
    }

    /** For a category made on a page, where the id is not known: finds it by its exact name. */
    public void deleteByNameAfterScenario(String name) {
        ctx.cleanups.add(() -> {
            ApiResult found = CategoryApi.list(ctx.api, ctx.adminToken(),
                    Map.of("search", name, "size", String.valueOf(PAGE_SIZE)));
            for (JsonNode category : found.data().path("content")) {
                if (category.path("name").asText().equals(name)) {
                    CategoryApi.deleteCategory(ctx.api, ctx.adminToken(), category.path("id").asLong());
                }
            }
        });
    }

    // ---------- read ----------

    /** The category created with this label in the feature file. */
    public Category labelled(String label) {
        Category category = labelled.get(label);
        if (category == null) {
            throw new IllegalStateException("No category \"" + label + "\" was created in this scenario");
        }
        return category;
    }

    /** Searching for these letters finds only the labelled categories of this scenario. */
    public String scenarioLetters() {
        return scenarioLetters;
    }

    /** The category the scenario talks about ("that category"). */
    public Category current() {
        if (current == null) {
            throw new IllegalStateException("No category was created in this scenario");
        }
        return current;
    }

    /** Counts every category by reading all the pages, without trusting totalElements. */
    public int countAll() {
        int count = 0;
        int page = 1;
        int found;
        do {
            ApiResult result = CategoryApi.list(ctx.api, ctx.adminToken(),
                    Map.of("page", String.valueOf(page), "size", String.valueOf(PAGE_SIZE)));
            if (result.status() != 200) {
                throw new IllegalStateException("Could not read the categories: " + result.body());
            }
            found = result.data().path("content").size();
            count += found;
            page++;
        } while (found == PAGE_SIZE);
        return count;
    }

    public boolean mainCategoryExists(String name) {
        ApiResult result = CategoryApi.mainCategories(ctx.api, ctx.adminToken());
        if (result.status() != 200) {
            throw new IllegalStateException("Could not read the main categories: " + result.body());
        }
        for (JsonNode category : result.data()) {
            if (category.path("name").asText().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    // ---------- names and bodies ----------

    public static ObjectNode body(String name, Long parentId) {
        ObjectNode body = Payloads.load("category/category.json");
        body.put("name", name);
        if (parentId != null) {
            body.put("parentId", parentId);
        }
        return body;
    }

    /** The unique name used for a label: its first 3 letters + this scenario's letters. */
    public String realName(String label) {
        return label.substring(0, 3) + scenarioLetters;
    }

    /** prefix + 5 random letters, e.g. "M1Axkqtz". Category names must be 3 to 10 characters. */
    public static String unique(String prefix) {
        return prefix + randomLetters(5);
    }

    /** A name with exactly this many letters that no main category uses yet. */
    public String unusedNameOfLength(int length) {
        for (int attempt = 0; attempt < 50; attempt++) {
            String name = randomLetters(length);
            if (!mainCategoryExists(name)) {
                return name;
            }
        }
        throw new IllegalStateException("No unused category name of length " + length + " was found");
    }

    public static String randomLetters(int length) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append((char) ('a' + ThreadLocalRandom.current().nextInt(26)));
        }
        return text.toString();
    }
}
