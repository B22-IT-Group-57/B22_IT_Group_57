@ui
Feature: Admin plant pages
  As an admin, I manage the plants in the Admin App
  so that clients can find and buy them.

  # Names such as "Boston Fern" are labels. Each test creates them with a unique real name.

  # ---------- Plant List page ----------

  @plant @224216V @TC_M2_UI_01
  Scenario: A guest who opens the admin plant list is sent to the Admin login page
    When a guest opens the admin plant list page
    Then the guest should see the Admin login page instead of the plant list

  @plant @224216V @TC_M2_UI_02 @bug @BUG_005
  Scenario: The plant list shows 10 plants per page in name order
    Given the admin is logged in to the Admin App
    And at least 11 plants exist in the admin plant list
    When the admin opens the plant list page
    Then the plant page should show the first 10 plants in name order with their category, price and quantity
    When the admin goes to the next plant page
    Then the plant page should show the plants that come after the first 10

  @plant @224216V @TC_M2_UI_03
  Scenario: Admin can find plants by part of the name in any letter case
    Given the admin is logged in to the Admin App
    And an admin plant "Boston Fern" exists
    And an admin plant "Maidenhair Fern" exists
    And an admin plant with unrelated letters exists
    When the admin opens the plant list page
    And the admin searches the plant page for part of those names in a different letter case
    Then only "Boston Fern" and "Maidenhair Fern" should be listed on the plant page

  @plant @224216V @TC_M2_UI_04
  Scenario: A search that matches nothing shows No plants found
    Given the admin is logged in to the Admin App
    When the admin opens the plant list page
    And the admin searches the plant page for a name that does not exist
    Then the plant page should show "No plants found" and no rows

  @plant @224216V @TC_M2_UI_05
  Scenario: Filtering by a main category shows the plants of all its sub-categories
    Given the admin is logged in to the Admin App
    And a main category "Indoor" exists
    And a sub-category "Ferns" exists under "Indoor"
    And a sub-category "Palms" exists under "Indoor"
    And a main category "Outdoor" exists
    And a sub-category "Cactus" exists under "Outdoor"
    And an admin plant "Boston Fern" exists in "Ferns"
    And an admin plant "Areca Palm" exists in "Palms"
    And an admin plant "Aloe Vera" exists in "Cactus"
    When the admin opens the plant list page
    And the admin filters the plant page by category "Indoor"
    Then only "Areca Palm" and "Boston Fern" should be listed on the plant page

  @plant @224216V @TC_M2_UI_06 @bug @BUG_006
  Scenario: The Low badge is shown only when the quantity is below 5
    Given the admin is logged in to the Admin App
    And an admin plant "Maidenhair Fern" exists with quantity 4
    And an admin plant "Lucky Bamboo" exists with quantity 5
    When the admin opens the plant list page
    And the admin searches the plant page for the plants of this test
    Then the plant "Maidenhair Fern" should show quantity 4 with a "Low" badge
    And the plant "Lucky Bamboo" should show quantity 5 without a badge

  @plant @224216V @TC_M2_UI_07
  Scenario: Admin can sort the plants by price from high to low
    Given the admin is logged in to the Admin App
    And an admin plant "Basil" exists with price "3.25"
    And an admin plant "Boston Fern" exists with price "15.00"
    And an admin plant "Areca Palm" exists with price "45.50"
    When the admin opens the plant list page
    And the admin searches the plant page for the plants of this test
    Then the plants should be listed in the order "Areca Palm, Basil, Boston Fern"
    When the admin clicks the Price column header
    Then the plants should be listed in the order "Basil, Boston Fern, Areca Palm"
    When the admin clicks the Price column header
    Then the plants should be listed in the order "Areca Palm, Boston Fern, Basil"
    And the plant prices should be shown as "45.50, 15.00, 3.25"

  # ---------- Add Plant page ----------

  @plant @224216V @TC_M2_UI_08
  Scenario: Admin can add a plant with valid details
    Given the admin is logged in to the Admin App
    And a main category "Indoor" exists
    And a sub-category "Ferns" exists under "Indoor"
    When the admin opens the plant list page
    And the admin clicks Add Plant
    Then the Add Plant page should open
    When the admin saves a plant "Peace Lily" in "Ferns" with price "12.5" and quantity "8"
    Then the plant page should show the message "Plant created successfully"
    And the plant "Peace Lily" should be listed in "Ferns" with price "12.50" and quantity "8"

  @plant @224216V @TC_M2_UI_09
  Scenario: The Category list on the Add Plant page has only sub-categories
    Given the admin is logged in to the Admin App
    And a main category "Indoor" exists
    And a main category "Garden" exists
    And a sub-category "Ferns" exists under "Indoor"
    And a sub-category "Roses" exists under "Garden"
    When the admin has opened the Add Plant page
    Then the plant Category options should include "Ferns" and "Roses"
    And the plant Category options should not include "Indoor" or "Garden"

  @plant @224216V @TC_M2_UI_10
  Scenario: Admin cannot add a plant with every field empty
    Given the admin is logged in to the Admin App
    And the admin has opened the Add Plant page
    When the admin saves the plant form with every field empty
    Then the error below "Plant Name" on the plant form should be "Plant name is required"
    And the error below "Category" on the plant form should be "Category is required"
    And the error below "Price" on the plant form should be "Price is required"
    And the error below "Quantity" on the plant form should be "Quantity is required"
    And the admin should stay on the Add Plant page and no plant should be saved

  @plant @224216V @TC_M2_UI_11
  Scenario: Admin cannot add a plant when the price is above the maximum
    Given the admin is logged in to the Admin App
    And a main category "Garden" exists
    And a sub-category "Roses" exists under "Garden"
    And the admin has opened the Add Plant page
    When the admin saves a plant "Silver Bonsai" in "Roses" with price "10000.01" and quantity "1"
    Then the error below "Price" on the plant form should be "Price cannot exceed 10000.00"
    And the admin should stay on the Add Plant page and no plant should be saved

  @plant @224216V @TC_M2_UI_12
  Scenario: Spaces around a plant name do not count towards its length
    Given the admin is logged in to the Admin App
    And a main category "Indoor" exists
    And a sub-category "Ferns" exists under "Indoor"
    And the admin has opened the Add Plant page
    When the admin saves a plant with the exact name "   Ab   " in "Ferns" with price "10.00" and quantity "5"
    Then the error below "Plant Name" on the plant form should be "Plant name must be between 3 and 25 characters"
    And the admin should stay on the Add Plant page and no plant should be saved

  @plant @224216V @TC_M2_UI_15
  Scenario: Cancel on the Add Plant page returns to the plant list without saving
    Given the admin is logged in to the Admin App
    And a main category "Indoor" exists
    And a sub-category "Ferns" exists under "Indoor"
    And the admin has opened the Add Plant page
    When the admin fills in a plant "Spider Plant" in "Ferns" with price "6.00" and quantity "10" and clicks Cancel
    Then the admin should be back on the plant list page
    And the plant "Spider Plant" should not be listed

  # ---------- Edit Plant page ----------

  @plant @224216V @TC_M2_UI_13
  Scenario: Admin can change the price of a plant
    Given the admin is logged in to the Admin App
    And an admin plant "Aloe Vera" exists with price "8.75"
    When the admin opens the plant list page
    And the admin clicks Edit on the plant "Aloe Vera"
    Then the Edit Plant page of "Aloe Vera" should open with its values filled in
    When the admin changes the plant price to "9.5" and saves
    Then the plant page should show the message "Plant updated successfully"
    And the plant "Aloe Vera" should be listed with price "9.50"

  @plant @224216V @TC_M2_UI_14
  Scenario: The edit page of a plant that does not exist says Plant not found
    Given the admin is logged in to the Admin App
    When the admin opens the edit page of a plant that does not exist
    Then the plant edit page should say "Plant not found"

  # ---------- Extra tests for my bugs (not in the Task 1 document) ----------

  @plant @224216V @extra @bug @BUG_006
  Scenario: The Low badges on the plant list match the low stock status from the API
    Given the admin is logged in to the Admin App
    And an admin plant "Maidenhair Fern" exists with quantity 4
    And an admin plant "Jade Plant" exists with quantity 5
    And an admin plant "Boston Fern" exists with quantity 6
    When the admin opens the plant list page
    And the admin searches the plant page for the plants of this test
    Then the plants should be listed in the order "Boston Fern, Jade Plant, Maidenhair Fern"
    And the API should report "Maidenhair Fern" as low stock, but not "Jade Plant" or "Boston Fern"
    And only the plant "Maidenhair Fern" should have a Low badge on the plant page
