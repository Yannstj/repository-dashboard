@ignore
Feature: Création d'une habitude, réutilisable par les autres scénarios

  Scenario:
    * def habitName = karate.get('habitName', 'Habitude')
    * def habitPosition = karate.get('habitPosition', uniquePosition())

    Given url baseUrl
    And path 'habits'
    And request { name: '#(habitName)', position: '#(habitPosition)' }
    When method post
    Then status 201
    * def habitId = response.id
