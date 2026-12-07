Feature: UC-4 Pause or Resume a Rule
  A PAUSED rule stays in the active list but is not evaluated (FR-6, FR-10, FR-15).
  The pause itself arrives here as a rule.changed event from the Watchlist Service.

  Scenario: A paused rule does not trigger
    Given "alice" has a PAUSED rule "AAPL" "PRICE_BELOW" 180.00
    When the price of "AAPL" is 175.00
    Then no alert is created
