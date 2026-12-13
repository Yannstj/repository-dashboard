@habits
Feature: Archive a habit

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def createdHabit = call read('classpath:karate/common/create-habit.feature')
    * def habitId = createdHabit.habitId

  Scenario: archives the habit, which disappears from the list
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id !contains habitId

  Scenario: archiving twice is still accepted
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

  Scenario: rejects an unknown habit
    Given path 'habits', unknownId, 'archive'
    When method post
    Then status 404
    And match response.detail == 'Habit not found: ' + unknownId

  Scenario: rejects an id that is not a UUID
    Given path 'habits', 'pas-un-uuid', 'archive'
    When method post
    Then status 400
