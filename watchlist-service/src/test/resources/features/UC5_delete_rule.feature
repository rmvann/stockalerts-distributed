Feature: UC-5 Delete a Rule
  A user deletes a rule; the other services are told so they stop using it (FR-5, FR-15).

  Scenario: User deletes a rule
    Given "alice" has an ACTIVE rule for "AAPL"
    When she deletes the rule
    Then the rule no longer appears in her lists
