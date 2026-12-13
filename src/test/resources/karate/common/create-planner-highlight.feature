@ignore
Feature: Création d'un temps fort du Planner, réutilisable par les autres scénarios

  Scenario:
    * def weekStart = karate.get('weekStart', uniqueMonday())
    * def highlightDay = karate.get('highlightDay', 'monday')
    * def highlightEmoji = karate.get('highlightEmoji', '✨')
    * def highlightText = karate.get('highlightText', 'Aller à la salle')

    Given url baseUrl
    And path 'planner', 'highlights'
    And request { weekStart: '#(weekStart)', day: '#(highlightDay)', emoji: '#(highlightEmoji)', text: '#(highlightText)' }
    When method post
    Then status 201
    * def highlightId = response.id
