@ignore
Feature: Création d'un objectif, réutilisable par les autres scénarios

  Scenario:
    * def goalHorizon = karate.get('goalHorizon', 'short_term')
    * def goalEmoji = karate.get('goalEmoji', '🏠')
    * def goalTitle = karate.get('goalTitle', 'Acheter un appartement')
    * def goalImageUrl = karate.get('goalImageUrl', 'https://exemple.fr/maison.jpg')
    * def goalStatus = karate.get('goalStatus', 'in_process')

    Given url baseUrl
    And path 'goals'
    And request { horizon: '#(goalHorizon)', emoji: '#(goalEmoji)', title: '#(goalTitle)', imageUrl: '#(goalImageUrl)', status: '#(goalStatus)' }
    When method post
    Then status 201
    * def goalId = response.id
