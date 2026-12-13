@ignore
Feature: Création d'une habitude prioritaire, réutilisable par les autres scénarios

  Scenario:
    * def priorityEmoji = karate.get('priorityEmoji', '📖')
    * def priorityText = karate.get('priorityText', 'Lire 20 minutes')

    Given url baseUrl
    And path 'priority-habits'
    And request { emoji: '#(priorityEmoji)', text: '#(priorityText)' }
    When method post
    Then status 201
    * def priorityId = response.id
