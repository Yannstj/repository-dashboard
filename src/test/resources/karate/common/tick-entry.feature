@ignore
Feature: Ticks a day for a habit, reusable by other scenarios

  Scenario:
    Given url baseUrl
    And path 'habits', habitId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 204
