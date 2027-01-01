@ui
Feature: Client registration page
  As a guest, I register on the Client App
  so that I can log in and buy plants.

  Background:
    Given the admin is authenticated with the API

  @account @224076N @TC_M5_UI_01
  Scenario: A guest can register with valid details and is not logged in automatically
    When a guest registers on the registration page with valid details
    Then the Client login page should show the message "Registration successful. Please log in."
    And the header should show that nobody is logged in

  @account @224076N @TC_M5_UI_02
  Scenario: A guest cannot register when every field is empty
    When a guest submits the registration page with every field empty
    Then the registration page should show "Full name is required" in red for "Full Name"
    And the registration page should show "Email is required" in red for "Email"
    And the registration page should show "Username is required" in red for "Username"
    And the registration page should show "Password is required" in red for "Password"
    And the registration page should show "Please confirm your password" in red for "Confirm Password"
    And the guest should stay on the registration page

  @account @224076N
  Scenario Outline: A guest cannot register with an invalid <field> - <reason>
    When a guest registers on the registration page with "<field>" set to "<value>"
    Then the registration page should show "<message>" in red for "<field>"
    And the guest should stay on the registration page

    @TC_M5_UI_03
    Examples:
      | reason              | field | value           | message                            |
      | no top-level domain | Email | sashini@example | Please enter a valid email address |

    @TC_M5_UI_04
    Examples:
      | reason       | field    | value | message                                      |
      | 3 characters | Username | abc   | Username must be between 4 and 20 characters |

    @TC_M5_UI_06
    Examples:
      | reason            | field    | value      | message                                                    |
      | special character | Username | sashini-01 | Username can only contain letters, numbers and underscores |

    @TC_M5_UI_07
    Examples:
      | reason       | field    | value   | message                                      |
      | 7 characters | Password | Sec@12a | Password must be between 8 and 20 characters |

    @TC_M5_UI_08
    Examples:
      | reason              | field    | value     | message                                                                                  |
      | no uppercase letter | Password | secret123 | Password must contain at least one uppercase letter, one lowercase letter and one number |

    @TC_M5_UI_09
    Examples:
      | reason                 | field            | value      | message                |
      | different to password  | Confirm Password | Secret@124 | Passwords do not match |

    @TC_M5_UI_10
    Examples:
      | reason                       | field    | value | message                   |
      | taken in another letter case | Username | USER  | Username is already taken |

    @TC_M5_UI_11
    Examples:
      | reason             | field | value                 | message                     |
      | already registered | Email | user@qatraining.local | Email is already registered |

    @TC_M5_UI_12
    Examples:
      | reason            | field    | value | message                   |
      | reserved by admin | Username | admin | Username is already taken |

  @account @224076N @TC_M5_UI_05
  Scenario: A guest can register with a username of exactly 4 characters
    When a guest registers on the registration page with a new username of 4 characters
    Then the Client login page should show the message "Registration successful. Please log in."

  @account @224076N @TC_M5_UI_13
  Scenario: Passwords are masked on the registration page
    When a guest types "Secret@123" in both password fields on the registration page
    Then the "Password" field should hold "Secret@123" but show it masked
    And the "Confirm Password" field should hold "Secret@123" but show it masked

  @account @224076N @TC_M5_UI_14
  Scenario: A logged-in client is sent to the Plant Catalog instead of the registration page
    Given the client is logged in to the Client App
    And the client is on the Plant Catalog page
    And the header should show the client "user" as logged in
    When the client opens the registration page
    Then the client should be on the Plant Catalog page
    And the registration form should not be shown
