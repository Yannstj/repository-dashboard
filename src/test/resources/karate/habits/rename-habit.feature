@habits
Feature: Renommer une habitude

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def createdHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Sport' }
    * def habitId = createdHabit.habitId

  Scenario: renomme l'habitude et garde sa position
    Given path 'habits', habitId, 'name'
    And request { name: '  Gym ' }
    When method put
    Then status 204

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + habitId + "')]")
    And match ownHabits[0].name == 'Gym'
    And match ownHabits[0].position == createdHabit.habitPosition

  Scenario: refuse un nom composé d'espaces
    Given path 'habits', habitId, 'name'
    And request { name: '   ' }
    When method put
    Then status 400
    And match response.detail == 'Habit name must not be blank'

  Scenario: refuse une requête sans nom
    Given path 'habits', habitId, 'name'
    And request {}
    When method put
    Then status 400

  Scenario: refuse une habitude inconnue
    Given path 'habits', unknownId, 'name'
    And request { name: 'Gym' }
    When method put
    Then status 404
    And match response.detail == 'Habit not found: ' + unknownId

  Scenario: refuse un identifiant qui n'est pas un UUID
    Given path 'habits', 'pas-un-uuid', 'name'
    And request { name: 'Gym' }
    When method put
    Then status 400

  Scenario: refuse de renommer une habitude archivée
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits', habitId, 'name'
    And request { name: 'Gym' }
    When method put
    Then status 409
    And match response.detail == 'Habit is archived: ' + habitId
