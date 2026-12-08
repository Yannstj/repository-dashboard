@ignore
Feature: Coche un jour pour une habitude, réutilisable par les autres scénarios

  Scenario:
    Given url baseUrl
    And path 'habits', habitId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 204
