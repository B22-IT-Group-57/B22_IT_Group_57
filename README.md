# B22_IT_Group_57 – QA Training App Test Automation

IS4600 IT Quality Assurance · University of Moratuwa · Batch 22 · Group 57

Automated API and UI tests for the **QA Training App**, written with:

| Tool | Version | What it does |
|---|---|---|
| Java | 21 | Language |
| Maven | 3.9+ | Builds the project and runs the tests |
| Cucumber (JVM) | 7.26.0 | Runs the `.feature` files (Gherkin) and matches each line to a step method |
| Playwright for Java | 1.66.1 | Sends API requests and drives the browser (Chromium) |
| JUnit 5 Platform | 5.13.3 | Test runner under Cucumber |
| PicoContainer | 7.26.0 | Gives every step class the same `TestContext` inside one scenario |
| Jackson | 2.23.1 | Reads and writes JSON |
| Allure | 3.2.0 | HTML test report |

---

## Contents

1. [Who owns what](#1-who-owns-what)
2. [What you need installed](#2-what-you-need-installed)
3. [Get the code](#3-get-the-code)
4. [Set the passwords (never commit them)](#4-set-the-passwords-never-commit-them)
5. [Set up in IntelliJ IDEA](#5-set-up-in-intellij-idea)
6. [Set up in VS Code](#6-set-up-in-vs-code)
7. [Run the tests](#7-run-the-tests)
8. [Project structure](#8-project-structure)
9. [How the framework works](#9-how-the-framework-works)
10. [Shared (common) code you must reuse](#10-shared-common-code-you-must-reuse)
11. [How to add your own tests, step by step](#11-how-to-add-your-own-tests-step-by-step)
12. [Tags](#12-tags)
13. [Rules for everyone](#13-rules-for-everyone)
14. [Git workflow](#14-git-workflow)
15. [Troubleshooting](#15-troubleshooting)

---

## 1. Who owns what

Login and logout are **not tested**. They are only used as preconditions, through the shared Auth code (section 10).

| Member | Module | Folder name | Tag | APIs to test |
|---|---|---|---|---|
| 1 | Admin – Categories | `category` | `@category` | GET/POST `/api/admin/categories`, GET/PUT/DELETE `/api/admin/categories/{id}`, GET `/api/admin/categories/main` |
| 2 | Admin – Plants | `plant` | `@plant` | GET/POST `/api/admin/plants`, GET/PUT `/api/admin/plants/{id}`, GET `/api/admin/categories/sub` |
| 3 | Admin – Sales & Stock | `sales` | `@sales` | GET/POST `/api/admin/sales`, DELETE `/api/admin/sales/{id}`, GET `/api/admin/plants/in-stock`, DELETE `/api/admin/plants/{id}` |
| 4 | Admin – Users & Dashboard | `users` | `@users` | GET `/api/admin/users`, PATCH `/api/admin/users/{id}/deactivate`, PATCH `/api/admin/users/{id}/activate`, GET `/api/admin/dashboard/summary` |
| 5 | Client – Authentication & Account | `account` | `@account` | POST `/api/client/public/auth/register`, GET `/api/client/me` |
| 6 | Client – Catalog & Purchases | `catalog` | `@catalog` | GET `/api/client/public/plants`, GET `/api/client/public/plants/{id}`, GET `/api/client/public/categories`, GET `/api/client/plants/{id}/buy-info`, POST/GET `/api/client/purchases` |

You also add a tag with **your own index number** (for example `@224150L`) to every scenario you write, so each person's work can be run and marked on its own.

---

## 2. What you need installed

| Software | Check it with | Notes |
|---|---|---|
| **JDK 21** | `java -version` | Temurin / Oracle / Microsoft builds are all fine |
| **Maven 3.9+** | `mvn -v` | IntelliJ has Maven built in. In VS Code or a terminal you need it installed and on your `PATH` |
| **Git** | `git --version` | |
| **MySQL 8** + the **QA Training App jar** | – | The app must be running on `http://localhost:8080` while the tests run |
| Internet (first run only) | – | Playwright downloads its browsers (several hundred MB) the first time **any** test runs, API tests included. Install them first, see below |

Install the Playwright browsers once on each laptop, from the project folder. This avoids a timeout during the first test run:

```powershell
mvn test-compile exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.classpathScope=test" "-Dexec.args=install"
```

If `mvn` is not on your `PATH`, run it from IntelliJ's Terminal with the full path to IntelliJ's bundled `mvn.cmd`.

Start the app before running any test:

```powershell
java -jar qa-training-app.jar
```

Wait for `Tomcat started on port 8080`, then open `http://localhost:8080/api/health`. It should show `"status":"UP"`.

Default accounts (from the SRS): **Admin** `admin` and **Client** `user`. Ask the group for the passwords; they are **not** stored in this repository.

---

## 3. Get the code

```bash
git clone <repository-url>
cd B22_IT_Group_57
git checkout -b feature/<your-index>-<module>     # e.g. feature/224150L-catalog
```

Never work directly on `main` (see section 14).

---

## 4. Set the passwords (never commit them)

The framework reads the two passwords from **environment variables**:

| Variable | Value |
|---|---|
| `ADMIN_PASSWORD` | the Admin password |
| `CLIENT_PASSWORD` | the Client (`user`) password |

If one is missing, the test stops with `Environment variable ADMIN_PASSWORD is not set`.

**PowerShell (Windows)**, for the current terminal window:
```powershell
$env:ADMIN_PASSWORD="<admin password>"
$env:CLIENT_PASSWORD="<client password>"
```

**Command Prompt (Windows):**
```cmd
set ADMIN_PASSWORD=<admin password>
set CLIENT_PASSWORD=<client password>
```

**Git Bash / macOS / Linux:**
```bash
export ADMIN_PASSWORD='<admin password>'
export CLIENT_PASSWORD='<client password>'
```

For IntelliJ and VS Code, see sections 5 and 6. Everything else (URL, headless, timeout, usernames) is in `src/test/resources/config.properties`.

---

## 5. Set up in IntelliJ IDEA

### 5.1 Open the project
1. **File → Open…** and choose the `B22_IT_Group_57` folder (the one with `pom.xml`). Choose **Open as Project** and **Trust Project**.
2. IntelliJ detects Maven and downloads the libraries. Wait until the progress bar at the bottom finishes. If it doesn't start, open the **Maven** tool window (right side) and click **Reload All Maven Projects** (the circular arrows).
3. **File → Project Structure → Project**: set **SDK = 21** and **Language level = 21**.

### 5.2 Install the plugins
**File → Settings → Plugins → Marketplace**, install:
- **Cucumber for Java** (it also installs **Gherkin**)

Restart IntelliJ. Feature files are now coloured, and **Ctrl + click** on a step line jumps to its Java method.

### 5.3 Put the passwords in the run configuration templates (do this once)
**Run → Edit Configurations… → Edit configuration templates…** (link at the bottom left).

1. Select **JUnit**, and in **Environment variables** enter:
   ```
   ADMIN_PASSWORD=<admin password>;CLIENT_PASSWORD=<client password>
   ```
2. Select **Cucumber Java** and enter the same **Environment variables**. Also set:
   - **Glue:** `lk.uom.qa`
   - **Main class:** `io.cucumber.core.cli.Main` (usually already filled in)
3. Click **OK**. Every new run configuration now gets the passwords automatically. These settings stay on your own laptop (`.idea/` is git-ignored), so the passwords never reach GitHub.

> If you already created run configurations before doing this, delete them (Run → Edit Configurations → select → minus button) so they are recreated from the template.

### 5.4 Run tests in IntelliJ
| What | How |
|---|---|
| **All tests** | Open `src/test/java/lk/uom/qa/runners/RunCucumberTest.java` → green ▶ next to the class → **Run** |
| **One feature file** | Open the `.feature` file → green ▶ next to `Feature:` → **Run** |
| **One scenario** | Green ▶ next to that `Scenario:` line |
| **With Maven** | Maven tool window → `Lifecycle` → double-click `clean`, then `test`. Or use the IntelliJ Terminal with the commands in section 7 |
| **Watch the browser** | Add `-Dheadless=false` to **VM options** of the run configuration |

---

## 6. Set up in VS Code

### 6.1 Install the extensions
- **Extension Pack for Java** (Microsoft): Java language support, the test runner and **Maven for Java**
- **Cucumber (Gherkin) Full Support** (Alexander Krechik): colours `.feature` files and lets you **Ctrl + click** a step to jump to its Java method

### 6.2 Open the project
**File → Open Folder…** → `B22_IT_Group_57`. When asked, choose **Yes, trust** and let the Java extension import the Maven project (bottom-right status bar).
If Java 21 isn't picked up: **Ctrl + Shift + P → Java: Configure Java Runtime** and select JDK 21.

### 6.3 Let the Cucumber extension find the Java steps
Create `.vscode/settings.json` (it's git-ignored, so it stays on your laptop):

```json
{
  "cucumberautocomplete.steps": ["src/test/java/**/*.java"],
  "cucumberautocomplete.syncfeatures": "src/test/resources/features/**/*.feature",
  "cucumberautocomplete.strictGherkinCompletion": true
}
```

### 6.4 Run tests in VS Code
Use the **integrated terminal** (**Ctrl + `**). Set the passwords first (section 4), in the same terminal, then use the commands in section 7.

---

## 7. Run the tests

Always start the app first (section 2), and set the passwords in the same terminal (section 4).
Use `mvn clean test` rather than `mvn test`, so old results don't mix into the report.

| Goal | Command |
|---|---|
| Run **everything** | `mvn clean test` |
| Only **API** tests | `mvn clean test -Dcucumber.filter.tags="@api"` |
| Only **UI** tests | `mvn clean test -Dcucumber.filter.tags="@ui"` |
| One **module** | `mvn clean test -Dcucumber.filter.tags="@catalog"` |
| One **member's** tests | `mvn clean test -Dcucumber.filter.tags="@catalog and @224150L"` |
| One **test case** | `mvn clean test -Dcucumber.filter.tags="@TC_M6_API_01"` |
| Only the **bug** tests | `mvn clean test -Dcucumber.filter.tags="@bug"` |
| Exclude something | `mvn clean test -Dcucumber.filter.tags="@catalog and not @ui"` |
| One **feature file** | `mvn clean test -Dcucumber.features="src/test/resources/features/api/catalog/catalog.feature"` |
| **See the browser** | add `-Dheadless=false` to any command above |
| Different app URL | add `-Dbase.url=http://localhost:9090` |

In PowerShell, keep the double quotes around the tag expression exactly as shown.

### Reports
| Report | Where / how |
|---|---|
| Console | Every step is printed (`pretty` plugin), with a summary at the end |
| JUnit XML | `target/surefire-reports/` |
| **Allure** (best) | `mvn allure:serve` opens the report in your browser. `mvn allure:report` writes it to `target/site/allure-maven-plugin/` |

A failed UI scenario automatically gets a **full-page screenshot** attached in the Allure report.

---

## 8. Project structure

```text
B22_IT_Group_57/
├── pom.xml                      Maven: libraries and plugins
├── README.md                    this file
├── .gitignore                   ignores target/, .idea/, .vscode/, local files
└── src/test/
    ├── java/lk/uom/qa/
    │   ├── runners/             RunCucumberTest.java – starts Cucumber (do not change)
    │   ├── config/              Config.java – reads config.properties + passwords
    │   ├── context/             TestContext.java – shared state for ONE scenario
    │   ├── hooks/               Hooks.java – opens/closes Playwright, screenshots, clean-up
    │   ├── api/
    │   │   ├── common/          ApiClient, ApiResult, AuthApi (shared – do not change without review)
    │   │   └── <module>/        one API client per module, e.g. catalog/CatalogApi.java
    │   ├── pages/
    │   │   ├── common/          shared page parts (if any)
    │   │   └── <module>/        Page Objects, e.g. catalog/PlantCatalogPage.java
    │   ├── steps/
    │   │   ├── common/          AuthSteps, ApiResponseSteps, ApplicationHealthSteps (shared)
    │   │   └── <module>/        your step definitions, e.g. catalog/CatalogSteps.java
    │   └── support/
    │       ├── common/          Payloads (JSON templates), UiSession (UI login)
    │       └── <module>/        your test-data helpers
    └── resources/
        ├── config.properties    URL, headless, timeout, usernames (no passwords)
        ├── allure.properties    where Allure writes its results
        ├── features/
        │   ├── api/<module>/    API feature files
        │   └── ui/<module>/     UI feature files
        └── payloads/<module>/   JSON request templates
```

`<module>` is one of: `category`, `plant`, `sales`, `users`, `account`, `catalog`.

**How this maps to the Week 11 lecture (slide 8).** We use Cucumber, so:
- `features/` + `steps/` replace `tests/api` and `tests/ui`.
- `hooks/` + `context/` replace `base/BaseApiTest` and `BaseUiTest`.
- `api/` (API clients), `pages/` (Page Objects) and `config/` are the same as on the slide.

---

## 9. How the framework works

Every test passes through the same layers. **Each layer has one job.**

```text
Feature file (.feature)     WHAT is tested, in plain English (Gherkin). No code.
        │
        ▼
Step definitions (steps/)   Glue code. Calls the API client / Page Object,
                            stores the result, and does ALL the assertions.
        │
        ▼
API client (api/)           Sends ONE request, returns ApiResult.  NO assertions.
Page Object (pages/)        Finds elements, clicks, types.         NO assertions.
        │
        ▼
Playwright  ──►  QA Training App (http://localhost:8080)
```

What happens in every scenario (you don't write any of this; it's in `Hooks.java`):

1. **Before every scenario:** a new `TestContext` is created and an API request context is opened.
2. **Before `@ui` scenarios:** a Chromium browser page is opened (1280×800, headless unless `-Dheadless=false`).
3. Your steps run. They share data through the same `TestContext` object.
4. **After every scenario,** even when it failed:
   - A screenshot is attached if a UI scenario failed.
   - Your **clean-up actions** run, newest first.
   - The page and the API context are closed.

---

## 10. Shared (common) code you must reuse

Do **not** write your own login code, your own HTTP code or your own status-code checks. Use these.

### 10.1 Common steps you can use in any feature file

| Step (copy exactly) | What it does | File |
|---|---|---|
| `Given the admin is authenticated with the API` | Logs in as Admin through the API and saves the token (`ctx.adminToken()`) | `AuthSteps` |
| `Given the client is authenticated with the API` | Logs in as Client `user` and saves the token (`ctx.clientToken()`) | `AuthSteps` |
| `Given the admin is logged in to the Admin App` | **UI**: logs in through the API and puts the session into the browser, so the Admin pages open already logged in (no clicking on the login page) | `AuthSteps` |
| `Given the client is logged in to the Client App` | **UI**: the same for the Client App | `AuthSteps` |
| `Then the response status code should be {int}` | Checks `ctx.lastResponse` status, e.g. `200`, `400`, `404` | `ApiResponseSteps` |
| `Then the response should be successful with message {string}` | Checks `success = true` and the exact `message` | `ApiResponseSteps` |
| `Then the response should fail with message {string}` | Checks `success = false` and the exact `message` | `ApiResponseSteps` |
| `Then the response error for {string} should be {string}` | Checks one field error, e.g. `"price"` → `"Price must be greater than 0"` | `ApiResponseSteps` |

> **Important:** the `ApiResponseSteps` read `ctx.lastResponse`. So in **your** `When` step, always store the result:
> `ctx.lastResponse = CatalogApi.search(ctx.api, "Rose");`

The `the admin/client is logged in to the … App` steps must come **before** the step that opens a page, and the scenario must be tagged `@ui`.

### 10.2 `TestContext`: shared state for one scenario
Every step class gets it in its constructor (PicoContainer does this automatically):

```java
public class CatalogSteps {
    private final TestContext ctx;
    public CatalogSteps(TestContext ctx) { this.ctx = ctx; }
}
```

| Field / method | Use it for |
|---|---|
| `ctx.api` | Pass to every API client call |
| `ctx.page()` | The browser page (only in `@ui` scenarios; throws a clear error otherwise) |
| `ctx.adminToken()` / `ctx.clientToken()` | The token from the Auth steps (throws "not logged in" if the Auth step is missing) |
| `ctx.lastResponse` | The latest `ApiResult`. Set it in `When`. Read it with `ctx.lastResponse()`, which gives a clear error if it was never set |
| `ctx.data` | Pass values between your steps, e.g. `ctx.data.put("plantName", name)` |
| `ctx.cleanups` | Add an action that deletes what your test created (see 11.6) |

A new `TestContext` is created for **every scenario**, so nothing leaks from one test to another.

### 10.3 `ApiClient`: the only way to send a request
```java
ApiResult r = ApiClient.send(ctx.api, "POST", "/api/admin/plants", ctx.adminToken(), body, null);
//                           context  method  path                 token (or null) body   query map (or null)
```
- It **never throws** on 400/401/403/404/409, so you can test error cases.
- `body` can be a Jackson `ObjectNode`, a `Map`, or a **`String`** (sent exactly as written, useful for broken JSON).
- Query parameters: `Map.of("search", "Rose", "page", "2")`.

### 10.4 `ApiResult`: what a request returns
| Method | Returns |
|---|---|
| `status()` | HTTP status code |
| `body()` | Full JSON body (`JsonNode`) |
| `success()` | `success` flag |
| `message()` | `message` text |
| `data()` | the `data` object, e.g. `r.data().path("id").asLong()`, `r.data().path("content")` for lists |
| `error("price")` | the field error from `errors` |

### 10.5 Other helpers
| Helper | Use |
|---|---|
| `Payloads.load("catalog/plant.json")` | Loads `src/test/resources/payloads/catalog/plant.json` as a fresh `ObjectNode`; then `body.put("name", "X")` |
| `Config.baseUrl()`, `Config.headless()`, `Config.timeoutMs()` | Settings. Never write the URL or a password in code |
| `AuthApi` / `UiSession` | Used by the Auth steps. You normally don't call them directly |

---

## 11. How to add your own tests, step by step

The working example is **Member 6 (`catalog`)**. Copy its pattern:

| Layer | Example file |
|---|---|
| API feature | `src/test/resources/features/api/catalog/catalog.feature` |
| UI feature | `src/test/resources/features/ui/catalog/catalog.feature` |
| API client | `src/test/java/lk/uom/qa/api/catalog/CatalogApi.java` |
| Plant API client (used to create and delete test plants) | `src/test/java/lk/uom/qa/api/plant/PlantApi.java` |
| Page Object | `src/test/java/lk/uom/qa/pages/catalog/PlantCatalogPage.java` |
| API steps | `src/test/java/lk/uom/qa/steps/catalog/CatalogSteps.java` |
| UI steps | `src/test/java/lk/uom/qa/steps/catalog/CatalogUiSteps.java` |
| Payload | `src/test/resources/payloads/catalog/plant.json` |

Below, replace `catalog` / `Catalog` with your module (`category`, `plant`, `sales`, `users`, `account`).

### 11.1 Create your branch
```bash
git checkout main
git pull
git checkout -b feature/<your-index>-<module>
```

### 11.2 Write the feature file first
Location: `src/test/resources/features/api/<module>/<module>.feature` (and `features/ui/<module>/` for UI).
You can split by topic if one file gets long, e.g. `plant-create.feature`.

```gherkin
@api
Feature: Plant catalog API
  As a guest, I browse the plant catalog
  so that I can find plants to buy.

  Background:
    Given the admin is authenticated with the API

  @catalog @224150L @TC_M6_API_01
  Scenario: A guest can find a plant by name
    And a plant exists in the catalog
    When a guest searches the catalog for that plant
    Then the response status code should be 200
    And the response should be successful with message "Plants retrieved successfully"
    And the search results should contain only that plant
```

Rules for feature files:
- **Feature level:** `@api` or `@ui` (the `@ui` tag is what opens a browser).
- **Every scenario:** module tag + your index + the test case ID from our test case document, e.g. `@catalog @224150L @TC_M6_API_01`.
- **One scenario = one test case.**
- Write scenario titles as sentences saying what is proven, e.g. "Admin cannot create a plant when the price is 0". Don't start with "Verify", "Check" or "Observe".
- **Reuse the common steps** from 10.1 for login and response checks.
- Use names, not database IDs (IDs change on every machine).

**Data-driven tests (same check, different values): use a Scenario Outline.**
```gherkin
  @plant @224216V
  Scenario Outline: Admin cannot create a plant with an invalid price
    When the admin creates a plant with price "<price>"
    Then the response status code should be 400
    And the response error for "price" should be "<message>"

    @TC_M2_API_05
    Examples: zero
      | price | message                      |
      | 0     | Price must be greater than 0 |

    @TC_M2_API_06
    Examples: negative
      | price | message                      |
      | -5    | Price must be greater than 0 |
```
Using one `Examples:` block per test case keeps each row's own TC tag.

**Tip:** after writing the feature file, run it once. Cucumber prints ready-made Java method stubs for every step that has no code yet. Copy them into your steps class.

### 11.3 Add your API client (`api/<module>/<Module>Api.java`)
One static method per endpoint. It only **sends and returns**. **No assertions, no `if`s.**

```java
package lk.uom.qa.api.catalog;

public final class CatalogApi {
    private CatalogApi() { }

    public static ApiResult search(APIRequestContext api, String text) {
        return ApiClient.send(api, "GET", "/api/client/public/plants", null, null,
                Map.of("search", text));
    }

    public static ApiResult buyInfo(APIRequestContext api, String token, long plantId) {
        return ApiClient.send(api, "GET", "/api/client/plants/" + plantId + "/buy-info", token, null, null);
    }
}
```

If you need **another module's endpoint to prepare data** (for example Member 3 needs to create a plant, which Member 2 owns), **reuse that module's API client**. Don't make a second copy. If the method doesn't exist yet, add it to that module's client in a small PR and tell its owner.

### 11.4 Add your Page Object (`pages/<module>/<Name>Page.java`), UI only
- One class per page. The constructor takes the `Page`.
- **Locators are private.** Prefer `page.getByTestId("...")`, because the app has `data-testid` attributes (find them with F12 → Elements).
- Public methods are **user actions** (`open()`, `search(text)`, `buy(qty)`) or **getters that return a `Locator`** (`plantNames()`, `errorMessage()`).
- **No assertions. No `Thread.sleep` / `waitForTimeout`.** Playwright waits automatically.
- Use paths that start with `/`, e.g. `page.navigate("/client/plants")`. The base URL comes from config.

```java
public class PlantCatalogPage {
    private final Page page;
    private final Locator searchBox;
    private final Locator searchButton;
    private final Locator plantNames;

    public PlantCatalogPage(Page page) {
        this.page = page;
        this.searchBox    = page.getByTestId("catalog-search");
        this.searchButton = page.getByTestId("catalog-search-button");
        this.plantNames   = page.getByTestId("plant-grid").locator(".plant-name");
    }

    public void open()                { page.navigate("/client/plants"); }
    public void search(String text)   { searchBox.fill(text); searchButton.click(); }
    public Locator plantNames()       { return plantNames; }
}
```

### 11.5 Write your step definitions (`steps/<module>/<Module>Steps.java`)
- Constructor takes `TestContext`.
- **`Given`:** prepare data (through API clients), and register a clean-up.
- **`When`:** do **one** action. For API, **store the result in `ctx.lastResponse`**.
- **`Then`:** assert. Use the **common** steps for status/message/field error, and write your own only for things specific to your module (values in `data`, list contents, UI text).
- API asserts: JUnit `assertEquals(expected, actual, "Response body: " + ctx.lastResponse.body())`. Always include the body in the message, so a failure explains itself.
- UI asserts: Playwright's `assertThat(locator).hasText(...)`, `.isVisible()`, `.isDisabled()`. They retry until the page is ready.
- **Before writing a step, search the project (Ctrl + Shift + F) for the sentence.** If two classes define the same sentence, Cucumber stops with a *DuplicateStepDefinition* error for **everyone**.
- Make your step sentences specific to your module, e.g. "a guest searches the catalog for that plant", not just "I search".

```java
public class CatalogSteps {
    private final TestContext ctx;
    public CatalogSteps(TestContext ctx) { this.ctx = ctx; }

    @When("a guest searches the catalog for that plant")
    public void guestSearches() {
        ctx.lastResponse = CatalogApi.search(ctx.api, (String) ctx.data.get("plantName"));
    }

    @Then("the search results should contain only that plant")
    public void onlyThatPlant() {
        JsonNode plants = ctx.lastResponse.data().path("content");
        assertEquals(1, plants.size(), "Response body: " + ctx.lastResponse.body());
        assertEquals(ctx.data.get("plantName"), plants.get(0).path("name").asText());
    }
}
```

UI steps follow the same idea, but use the Page Object and `ctx.page()` (see `CatalogUiSteps.java`).

### 11.6 Test data: create your own, and clean it up
The app has **no reset endpoint**, and all six of us share the same kind of database. So:

1. **Create the data your test needs** in a `Given` step, through the API, with a **unique name**:
   `"M6 Plant " + System.currentTimeMillis() % 1_000_000` (keep names within the field's length limit).
2. **Register a clean-up right after creating it.** It runs after the scenario, even if the test failed:
   ```java
   long id = created.data().path("id").asLong();
   ctx.cleanups.add(() -> PlantApi.deletePlant(ctx.api, ctx.adminToken(), id));
   ```
   Clean-ups run newest first, so a plant you created after its category is deleted before that category.
3. **Delete only what your scenario created.** Never "delete everything", because that destroys other members' data.
4. Read IDs from responses. Never hard-code an ID like `17`.
5. If you need a JSON body, add a template to `src/test/resources/payloads/<module>/` and load it with `Payloads.load(...)`. Change only the fields your test is about.

### 11.7 Assertions that actually catch bugs (lecture weeks 9–10)
- Check the **values**, not just the status: status **and** message **and** the important fields in `data`.
- After a change (create/update/delete/purchase), do a **follow-up GET** and check the change was really saved (or really not saved, for negative tests).
- Assert what the **SRS says should happen**, not what the app happens to do.

### 11.8 Tests for known bugs
A test for a bug we reported must assert the **correct** (SRS) behaviour, so it **fails while the bug exists**. Tag it with the bug ID:
```gherkin
  @catalog @224150L @TC_M6_API_09 @bug @BUG_022
  Scenario: A client purchase reduces the plant stock
```
Never hide a known failure with `@Disabled`, and never flip the assertion to make it pass.

### 11.9 Run only your tests, then open a pull request
```bash
mvn clean test -Dcucumber.filter.tags="@<module> and @<your-index>"
git add .
git commit -m "Add catalog search API tests"
git pull origin main          # bring in teammates' changes, fix any conflict, run again
git push -u origin feature/<your-index>-<module>
```
Then on GitHub: **Compare & pull request** → base `main` → describe what you added → ask one teammate to review.

---

## 12. Tags

| Tag | Where | Meaning |
|---|---|---|
| `@api` / `@ui` | `Feature:` line | Layer. `@ui` opens a browser |
| `@category` `@plant` `@sales` `@users` `@account` `@catalog` | Scenario | Module |
| `@224150L` (your index) | Scenario | Who wrote it |
| `@TC_M6_API_01` | Scenario or `Examples:` | Test case ID from our test case document |
| `@bug` + `@BUG_022` | Scenario | Test for a reported bug (expected to fail until fixed) |
| `@setup` | Scenario | Framework smoke check (health), not a scored test |

Tags can be combined: `-Dcucumber.filter.tags="@catalog and @api and not @bug"`.

---

## 13. Rules for everyone

**Do**
- Work only in **your own module folders**.
- Reuse the **common** steps, `ApiClient`, `ApiResult`, `TestContext`, `Payloads` and the Auth steps.
- Keep every scenario **independent**: it must pass when run alone and in any order.
- Store API results in `ctx.lastResponse`.
- Clean up what you create.
- Run your tests before every push.

**Don't**
- Don't change anything in a `common` folder, `Hooks`, `TestContext`, `Config`, `pom.xml` or the runner without telling the group and getting a PR review.
- Don't put assertions in API clients or Page Objects.
- Don't hard-code URLs, passwords, tokens or IDs.
- Don't use `Thread.sleep` or `waitForTimeout`.
- Don't copy a step sentence that already exists.
- Don't commit `target/`, `.idea/`, `.vscode/` or any file containing a password.
- Don't run your tests at the same time as a teammate against the **same** database.

---

## 14. Git workflow

```bash
git checkout main && git pull                          # start from the latest main
git checkout -b feature/<your-index>-<module>          # your branch
# ... write tests ...
git status                                             # see what changed
git add .
git commit -m "Add <short description>"                # small commits, clear messages
git pull origin main                                   # get others' changes before pushing
git push -u origin feature/<your-index>-<module>
# open a Pull Request on GitHub → one teammate reviews → merge
```

- `main` is protected. Every change goes through a **reviewed pull request**. Every member must have at least one, because the lecturer checks the Git history.
- **Reviewer checklist** (Week 11, slide 24):
  - Is the test readable and well named?
  - Any hard-coded URLs, waits or secrets?
  - Any assertions inside Page Objects or API clients?
  - Does it follow this project structure?
- **Merge conflict?**
  1. Run `git pull origin main`.
  2. Open the file and keep the correct code, then delete the `<<<<<<<`, `=======` and `>>>>>>>` lines.
  3. Run `git add`, then `git commit`.
  4. Run the tests again.
  5. Run `git push`.

---

## 15. Troubleshooting

| Problem | Fix |
|---|---|
| `Environment variable ADMIN_PASSWORD is not set` | Set the passwords (section 4) in the **same** terminal, or in the IntelliJ run configuration template (5.3) |
| `Login failed for admin: 401 …` | The password is wrong |
| `ECONNREFUSED` / `connect refused localhost:8080` | The app isn't running. Start the jar and check `http://localhost:8080/api/health` |
| `Tests run: 0` | The runner found no feature files. Check the file is under `src/test/resources/features/` and ends in `.feature`. In IntelliJ, run `RunCucumberTest` or use Maven |
| `Undefined step` / step shown in yellow | No Java method matches the sentence. Check spelling and quotes, or copy the snippet Cucumber prints |
| `DuplicateStepDefinitionException` | Two methods have the same step sentence. Search (Ctrl + Shift + F) and rename yours |
| `Scenario is not tagged @ui` | You used `ctx.page()` in a scenario without `@ui` on the feature |
| `Admin is not logged in` / `Client is not logged in` | Add `Given the admin/client is authenticated with the API` (or the "logged in to the … App" step for UI) before your step |
| Playwright `Executable doesn't exist` / browser download fails | You need internet. Run the install command in section 2. If it still fails, delete `%USERPROFILE%\AppData\Local\ms-playwright` and run it again |
| UI test can't find an element | Check the `data-testid` with F12 → Elements. Run with `-Dheadless=false` to watch it |
| IntelliJ shows red imports | Maven tool window → **Reload All Maven Projects** |
| Old results in the Allure report | Use `mvn clean test`, not `mvn test` |
