Feature: UC-1 Select Acting User
  A user picks a username from the sample account list to act as that user (FR-1).

  Scenario: Selecting a user shows their rules
    Given the application is running with sample data
    When I select the user "alice"
    Then I see alice's rules
