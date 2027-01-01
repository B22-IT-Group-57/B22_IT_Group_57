@ui
Feature: Plant catalog and plant details pages
  As a guest, I browse the plant catalog in the Client App
  so that I can find plants and see whether I can buy them.

  Background:
    Given the admin is authenticated with the API

  @catalog @224150L @TC_M6_UI_01
  Scenario: The catalog page shows 12 plants per page with pagination
    Given at least 13 plants exist in the catalog
    When a guest opens the plant catalog page
    Then the catalog page should show 12 plants and the summary for page 1
    When the guest goes to the next catalog page
    Then the catalog page should show the rest of the plants and the summary for page 2

  @catalog @224150L @TC_M6_UI_02 @bug @BUG_021
  Scenario: A plant with no stock shows a red Out of Stock badge and cannot be bought
    Given a plant with stock 0 exists in the catalog
    When a guest searches for that plant on the catalog page
    Then that plant should show a "red" stock badge reading "Out of Stock"
    And the Buy button of that plant should be disabled

  @catalog @224150L @TC_M6_UI_03
  Scenario: A plant with stock 5 shows a green In Stock badge without the number
    Given a plant with stock 5 exists in the catalog
    When a guest searches for that plant on the catalog page
    Then that plant should show a "green" stock badge reading "In Stock"
    And the Buy button of that plant should be enabled

  @catalog @224150L @TC_M6_UI_04
  Scenario: Filtering the catalog page by a main category shows the plants of its sub-categories
    Given a main category with two sub-categories exists, each with one plant
    And a plant exists in a different main category
    When a guest filters the catalog page by that main category
    Then only the plants of that main category should be shown

  @catalog @224150L @TC_M6_UI_05
  Scenario: A guest who clicks Buy logs in and comes back to the Buy Plant page
    Given a plant with stock 10 exists in the catalog
    When a guest searches for that plant on the catalog page
    And the guest clicks Buy on that plant
    Then the guest should be sent to the login page
    When the guest logs in as the client
    Then the Buy Plant page of that plant should be shown

  @catalog @224150L @TC_M6_UI_06
  Scenario: The plant details page shows the plant's information
    Given a plant with stock 10 exists in the catalog
    When a guest opens the details page of that plant
    Then the details page should show the plant's name, category path, price, stock badge and an enabled Buy button

  @catalog @224150L @TC_M6_UI_07
  Scenario: Opening a plant that does not exist shows Plant not found
    When a guest opens the details page of a plant that does not exist
    Then the page should say "Plant not found"

  # ---------- Extra test (not in the Task 1 document) ----------

  @catalog @224150L @extra
  Scenario: A guest can search for a plant on the catalog page
    Given a plant exists in the catalog
    When a guest searches for that plant on the catalog page
    Then only that plant is shown
