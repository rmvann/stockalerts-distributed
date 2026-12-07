Feature: UC-6 Fetch Stock Prices
  Every polling round the system fetches prices only for symbols that have at least one ACTIVE rule
  (FR-7, NFR-6). Finnhub is never called in tests: the price client is mocked.

  Scenario: Only symbols with active rules are fetched
    Given an ACTIVE rule for "AAPL"
    And a PAUSED rule for "TSLA"
    When prices are fetched
    Then a price is requested for "AAPL"
    And no price is requested for "TSLA"
