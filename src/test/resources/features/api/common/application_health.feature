Feature: Application Availability

  Scenario: Verify that the application is accessible
    Given the application URL is configured
    When I send a request to the application
    Then the application should respond successfully