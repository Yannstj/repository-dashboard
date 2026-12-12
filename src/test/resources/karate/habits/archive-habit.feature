@habits
Feature: Archiver une habitude

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def createdHabit = call read('classpath:karate/common/create-habit.feature')
    * def habitId = createdHabit.habitId

  Scenario: archive l'habitude, qui disparaît de la liste
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id !contains habitId

  Scenario: archiver deux fois reste accepté
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

  Scenario: refuse une habitude inconnue
    Given path 'habits', unknownHabitId, 'archive'
    When method post
    Then status 404
    And match response.detail == 'Habit not found: ' + unknownHabitId

  Scenario: refuse un identifiant qui n'est pas un UUID
    Given path 'habits', 'pas-un-uuid', 'archive'
    When method post
    Then status 400
