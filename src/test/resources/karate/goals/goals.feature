@goals
Feature: Objectifs

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée un objectif puis le retrouve dans la liste
    * def createdGoal = call read('classpath:karate/common/create-goal.feature') { goalHorizon: 'long_term', goalEmoji: '🌍', goalTitle: 'Voyager', goalImageUrl: 'https://exemple.fr/monde.jpg', goalStatus: 'getting_started' }

    Given path 'goals'
    When method get
    Then status 200
    And match response contains { id: '#(createdGoal.goalId)', horizon: 'long_term', emoji: '🌍', title: 'Voyager', imageUrl: 'https://exemple.fr/monde.jpg', status: 'getting_started' }

  Scenario: utilise not_started, sans emoji ni image par défaut
    Given path 'goals'
    And request { horizon: 'short_term', title: 'Sans détail' }
    When method post
    Then status 201
    * def goalId = response.id

    Given path 'goals'
    When method get
    Then status 200
    And match response contains { id: '#(goalId)', horizon: 'short_term', emoji: '', title: 'Sans détail', imageUrl: '', status: 'not_started' }

  Scenario: ajoute les nouveaux objectifs en fin de liste
    * def firstGoal = call read('classpath:karate/common/create-goal.feature') { goalTitle: 'Premier' }
    * def secondGoal = call read('classpath:karate/common/create-goal.feature') { goalTitle: 'Second' }

    Given path 'goals'
    When method get
    Then status 200
    * def ownGoals = karate.jsonPath(response, "$[?(@.id=='" + firstGoal.goalId + "' || @.id=='" + secondGoal.goalId + "')]")
    And match ownGoals[*].title == ['Premier', 'Second']

  Scenario Outline: accepte le statut <status>
    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', status: '<status>' }
    When method post
    Then status 201

    Examples:
      | status           |
      | not_started      |
      | getting_started  |
      | in_process       |
      | gaining_momentum |
      | on_hold          |
      | accomplished     |

  Scenario: modifie tous les champs, horizon compris, sans changer la position
    * def firstGoal = call read('classpath:karate/common/create-goal.feature') { goalTitle: 'Avant' }
    * def secondGoal = call read('classpath:karate/common/create-goal.feature') { goalTitle: 'Après' }

    Given path 'goals', firstGoal.goalId
    And request { horizon: 'long_term', emoji: '🚀', title: 'Modifié', imageUrl: 'https://exemple.fr/fusee.jpg', status: 'accomplished' }
    When method put
    Then status 204

    Given path 'goals'
    When method get
    Then status 200
    * def ownGoals = karate.jsonPath(response, "$[?(@.id=='" + firstGoal.goalId + "' || @.id=='" + secondGoal.goalId + "')]")
    And match ownGoals[0] == { id: '#(firstGoal.goalId)', horizon: 'long_term', emoji: '🚀', title: 'Modifié', imageUrl: 'https://exemple.fr/fusee.jpg', status: 'accomplished' }
    And match ownGoals[1].id == secondGoal.goalId

  Scenario: supprime un objectif
    * def createdGoal = call read('classpath:karate/common/create-goal.feature')

    Given path 'goals', createdGoal.goalId
    When method delete
    Then status 204

    Given path 'goals'
    When method get
    Then status 200
    And match response[*].id !contains createdGoal.goalId

  Scenario: refuse un titre vide ou de plus de 100 caractères
    * def tooLongTitle = 'x'.repeat(101)

    Given path 'goals'
    And request { horizon: 'short_term', title: '   ' }
    When method post
    Then status 400

    Given path 'goals'
    And request { horizon: 'short_term', title: '#(tooLongTitle)' }
    When method post
    Then status 400

  Scenario: refuse un emoji de plus de 16 caractères
    * def tooLongEmoji = 'x'.repeat(17)

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', emoji: '#(tooLongEmoji)' }
    When method post
    Then status 400

  Scenario: refuse une adresse d'image qui n'est pas en http(s) ou trop longue
    * def tooLongUrl = 'https://exemple.fr/' + 'x'.repeat(2000)

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', imageUrl: 'ftp://exemple.fr/a.jpg' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must start with http:// or https://'

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', imageUrl: '#(tooLongUrl)' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must not exceed 2000 characters'

  Scenario: refuse un horizon ou un statut inconnu
    Given path 'goals'
    And request { horizon: 'yearly', title: 'Objectif' }
    When method post
    Then status 400
    And match response.detail == 'Unknown goal horizon: yearly'

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', status: 'abandoned' }
    When method post
    Then status 400
    And match response.detail == 'Unknown goal status: abandoned'

  Scenario: refuse une requête sans horizon ou sans titre
    Given path 'goals'
    And request { title: 'Objectif' }
    When method post
    Then status 400

    Given path 'goals'
    And request { horizon: 'short_term' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour un objectif inconnu
    Given path 'goals', unknownId
    And request { horizon: 'short_term', title: 'Objectif' }
    When method put
    Then status 404

    Given path 'goals', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant invalide
    Given path 'goals', 'pas-un-uuid'
    When method delete
    Then status 400
