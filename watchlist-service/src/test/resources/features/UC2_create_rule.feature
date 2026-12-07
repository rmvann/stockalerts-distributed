Feature: UC-2 Create a Rule
  A user creates a new ACTIVE rule with a symbol, condition and threshold (FR-4, FR-8, FR-9, FR-15).

  Scenario: User creates a rule
    Given I am acting as "alice"
    When I create a rule "AAPL" "PRICE_BELOW" 180.00
    Then the rule appears in my active list with status "ACTIVE"

  Scenario: Invalid threshold is rejected
    Given I am acting as "alice"
    When I create a rule "AAPL" "PRICE_BELOW" 0
    Then I see an error
    And no rule is created
