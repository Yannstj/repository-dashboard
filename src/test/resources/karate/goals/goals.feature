@goals
Feature: Goals

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates a goal then finds it in the list
    * def createdGoal = call read('classpath:karate/common/create-goal.feature') { goalHorizon: 'long_term', goalEmoji: '🌍', goalTitle: 'Voyager', goalImageUrl: 'https://exemple.fr/monde.jpg', goalStatus: 'getting_started' }

    Given path 'goals'
    When method get
    Then status 200
    And match response contains { id: '#(createdGoal.goalId)', horizon: 'long_term', emoji: '🌍', title: 'Voyager', imageUrl: 'https://exemple.fr/monde.jpg', status: 'getting_started' }

  Scenario: defaults to not_started, with no emoji or image
    Given path 'goals'
    And request { horizon: 'short_term', title: 'Sans détail' }
    When method post
    Then status 201
    * def goalId = response.id

    Given path 'goals'
    When method get
    Then status 200
    And match response contains { id: '#(goalId)', horizon: 'short_term', emoji: '', title: 'Sans détail', imageUrl: '', status: 'not_started' }

  Scenario: appends new goals at the end of the list
    * def firstGoal = call read('classpath:karate/common/create-goal.feature') { goalTitle: 'Premier' }
    * def secondGoal = call read('classpath:karate/common/create-goal.feature') { goalTitle: 'Second' }

    Given path 'goals'
    When method get
    Then status 200
    * def ownGoals = karate.jsonPath(response, "$[?(@.id=='" + firstGoal.goalId + "' || @.id=='" + secondGoal.goalId + "')]")
    And match ownGoals[*].title == ['Premier', 'Second']

  Scenario Outline: accepts status <status>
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

  Scenario: updates all fields, horizon included, without changing the position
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

  Scenario: deletes a goal
    * def createdGoal = call read('classpath:karate/common/create-goal.feature')

    Given path 'goals', createdGoal.goalId
    When method delete
    Then status 204

    Given path 'goals'
    When method get
    Then status 200
    And match response[*].id !contains createdGoal.goalId

  Scenario: rejects an empty title or one longer than 100 characters
    * def tooLongTitle = 'x'.repeat(101)

    Given path 'goals'
    And request { horizon: 'short_term', title: '   ' }
    When method post
    Then status 400

    Given path 'goals'
    And request { horizon: 'short_term', title: '#(tooLongTitle)' }
    When method post
    Then status 400

  Scenario: rejects an emoji longer than 16 characters
    * def tooLongEmoji = 'x'.repeat(17)

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', emoji: '#(tooLongEmoji)' }
    When method post
    Then status 400

  Scenario: rejects an image URL that is not http(s), has spaces or is too long
    * def tooLongUrl = 'https://exemple.fr/' + 'x'.repeat(2000)

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', imageUrl: 'ftp://exemple.fr/a.jpg' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must start with http:// or https://'

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', imageUrl: 'http://' }
    When method post
    Then status 400

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', imageUrl: 'https://a b' }
    When method post
    Then status 400

    Given path 'goals'
    And request { horizon: 'short_term', title: 'Objectif', imageUrl: '#(tooLongUrl)' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must not exceed 2000 characters'

  Scenario: rejects an unknown horizon or status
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

  Scenario: rejects a request without horizon or title
    Given path 'goals'
    And request { title: 'Objectif' }
    When method post
    Then status 400

    Given path 'goals'
    And request { horizon: 'short_term' }
    When method post
    Then status 400

  Scenario: returns 404 for an unknown goal
    Given path 'goals', unknownId
    And request { horizon: 'short_term', title: 'Objectif' }
    When method put
    Then status 404

    Given path 'goals', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for an invalid id
    Given path 'goals', 'pas-un-uuid'
    When method delete
    Then status 400
