@ui
Feature: Known bugs in the Admin Users and Dashboard screens
  These scenarios check the correct behaviour, so they fail while the bug is still in the app.

  # The link in the Client Users card is named View users, so it must open the Users page.
  @users @224136B @extra @bug @BUG_015
  Scenario: The View users link on the Dashboard opens the Users page
    Given the admin is logged in to the Admin App
    When the admin opens the Dashboard
    And the admin clicks View users on the Dashboard
    Then the admin should be taken to the Users page

  # The app is called QA Training App, so the header must not read "Traning".
  @users @224136B @extra @bug @BUG_016
  Scenario: The Admin header shows the app name spelled correctly
    Given the admin is logged in to the Admin App
    When the admin opens the Dashboard
    Then the Admin header should show the app name "QA Training App" with no spelling mistake
