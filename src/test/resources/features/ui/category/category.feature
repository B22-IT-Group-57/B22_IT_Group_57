@ui
Feature: Admin category pages
  As an admin, I manage plant categories in the Admin App
  so that plants can be grouped correctly.

  # Names such as "Garden" are labels. Each test creates them with a unique real name.

  # ---------- Category List page ----------

  @category @224231L @TC_M1_UI_01
  Scenario: A guest who opens the category list is sent to the Admin login page
    When a guest opens the category list page
    Then the guest should be sent to the Admin login page

  @category @224231L @TC_M1_UI_02
  Scenario: The category list shows 10 categories per page in ID order
    Given the admin is logged in to the Admin App
    And at least 11 categories exist
    When the admin opens the category list page
    Then the category page should show 10 categories in ID order
    When the admin goes to the next category page
    Then the category page should show the next categories in ID order

  @category @224231L @TC_M1_UI_03
  Scenario: Admin can find categories by part of the name in any letter case
    Given the admin is logged in to the Admin App
    And a main category "Indoor" exists
    And a main category "Outdoor" exists
    And a main category with unrelated letters exists
    When the admin opens the category list page
    And the admin searches the category page for part of those names in a different letter case
    Then only "Indoor" and "Outdoor" should be listed on the category page

  @category @224231L @TC_M1_UI_04
  Scenario: A search that matches nothing shows No category found
    Given the admin is logged in to the Admin App
    When the admin opens the category list page
    And the admin searches the category page for a name that does not exist
    Then the category page should show "No category found" and no rows

  @category @224231L @TC_M1_UI_05
  Scenario: Filtering by a parent shows only its sub-categories
    Given the admin is logged in to the Admin App
    And a main category "Garden" exists
    And a sub-category "Roses" exists under "Garden"
    And a sub-category "Daisies" exists under "Garden"
    And a main category "Outdoor" exists
    And a sub-category "Cactus" exists under "Outdoor"
    When the admin opens the category list page
    And the admin filters the category page by parent "Garden"
    Then only "Roses" and "Daisies" should be listed on the category page

  @category @224231L @TC_M1_UI_06
  Scenario: Main categories come first when sorted by Parent and last when the order is reversed
    Given the admin is logged in to the Admin App
    And a main category "Outdoor" exists
    And a main category "Garden" exists
    And a sub-category "Cactus" exists under "Outdoor"
    And a sub-category "Roses" exists under "Garden"
    And a main category "Indoor" exists
    And a main category "Herbs" exists
    When the admin opens the category list page
    And the admin searches the category page for the categories of this test
    And the admin clicks the Parent column header
    Then the categories should be listed with the parents "none, none, none, none, Garden, Outdoor"
    And "Roses" should be listed before "Cactus"
    When the admin clicks the Parent column header
    Then the categories should be listed with the parents "Outdoor, Garden, none, none, none, none"
    And "Cactus" should be listed before "Roses"

  # ---------- Add Category page ----------

  @category @224231L @TC_M1_UI_07
  Scenario: Admin can add a main category
    Given the admin is logged in to the Admin App
    When the admin opens the category list page
    And the admin clicks Add Category
    Then the Add Category page should open
    When the admin saves a category "Climbers" without a parent
    Then the category page should show the message "Category created successfully"
    And the category "Climbers" should be listed as a main category

  @category @224231L @TC_M1_UI_08
  Scenario: Admin can add a sub-category by choosing a parent
    Given the admin is logged in to the Admin App
    And a main category "Garden" exists
    And the admin has opened the Add Category page
    When the admin saves a category "Tulip" under "Garden"
    Then the category page should show the message "Category created successfully"
    And the category "Tulip" should be listed under "Garden"

  @category @224231L @TC_M1_UI_09
  Scenario: Admin cannot add a category without a name
    Given the admin is logged in to the Admin App
    And the admin has opened the Add Category page
    When the admin saves a category with the exact name ""
    Then the category name error "Category name is required" should be shown in red
    And the admin should stay on the Add Category page and no category should be saved

  @category @224231L @TC_M1_UI_10
  Scenario: Spaces around a name do not count towards its length
    Given the admin is logged in to the Admin App
    And the admin has opened the Add Category page
    When the admin saves a category with the exact name "   Ab   "
    Then the category name error "Category name must be between 3 and 10 characters" should be shown in red
    And the admin should stay on the Add Category page and no category should be saved

  @category @224231L @TC_M1_UI_11
  Scenario: Admin cannot add a name that the same parent already has in a different letter case
    Given the admin is logged in to the Admin App
    And a main category "Garden" exists
    And a sub-category "Roses" exists under "Garden"
    And the admin has opened the Add Category page
    When the admin saves a category with the name of "Roses" in upper case under "Garden"
    Then the category name error "Category name already exists" should be shown in red
    And the admin should stay on the Add Category page and no category should be saved

  # ---------- Edit Category page ----------

  @category @224231L @TC_M1_UI_12
  Scenario: The parent list on the Edit page has only the other main categories
    Given the admin is logged in to the Admin App
    And a main category "Bamboo" exists
    And a main category "Outdoor" exists
    And a main category "Garden" exists
    And a sub-category "Roses" exists under "Garden"
    When the admin opens the category list page
    And the admin clicks Edit on "Garden"
    Then the Edit Category page of "Garden" should open
    And the Parent Category options should include "Bamboo" and "Outdoor"
    And the Parent Category options should not include "Garden" or "Roses"

  @category @224231L @TC_M1_UI_13
  Scenario: Admin can rename a category
    Given the admin is logged in to the Admin App
    And a main category "Bulbs" exists
    When the admin opens the category list page
    And the admin clicks Edit on "Bulbs"
    Then the Edit Category page of "Bulbs" should open
    When the admin changes the category name to "Succulent" and saves
    Then the category page should show the message "Category updated successfully"
    And the category "Succulent" should be listed as a main category
    And the category "Bulbs" should no longer be listed

  @category @224231L @TC_M1_UI_14
  Scenario: The edit page of a category that does not exist says Category not found
    Given the admin is logged in to the Admin App
    When the admin opens the edit page of a category that does not exist
    Then the edit page should say "Category not found"

  # ---------- Delete ----------

  @category @224231L @TC_M1_UI_15
  Scenario: Admin cannot delete a main category that has 1 sub-category
    Given the admin is logged in to the Admin App
    And a main category "Bulbs" exists
    And a sub-category "Tulips" exists under "Bulbs"
    When the admin opens the category list page
    And the admin clicks Delete on "Bulbs"
    Then a prompt should ask to confirm deleting "Bulbs"
    When the admin confirms the category deletion
    Then the category page should show the message "Category cannot be deleted because it has 1 sub-category."
    And the category "Bulbs" should be listed as a main category

  # ---------- Extra test for my bug (not in the Task 1 document) ----------

  @category @224231L @extra @bug @BUG_001
  Scenario: Reset clears the search box and the parent filter
    Given the admin is logged in to the Admin App
    And a main category "Garden" exists
    When the admin opens the category list page
    And the admin searches the category page for a name that does not exist
    And the admin filters the category page by parent "Garden"
    And the admin clicks Reset on the category page
    Then the category search box and parent filter should be empty
