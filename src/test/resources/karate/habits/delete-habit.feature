@habits
Feature: Permanent deletion of a habit

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def createdHabit = call read('classpath:karate/common/create-habit.feature')
    * def habitId = createdHabit.habitId

  Scenario: removes the habit from the list
    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id !contains habitId

  Scenario: also deletes its tick history
    * def entryYear = uniqueYear()
    * def entryDate = entryYear + '-12-08'
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(entryDate)' }

    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits', 'entries'
    And param month = entryYear + '-12'
    When method get
    Then status 200
    And match response == []

  Scenario: frees its position
    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits'
    And request { name: 'Remplaçante', position: '#(createdHabit.habitPosition)', category: 'tracker' }
    When method post
    Then status 201

  Scenario: also deletes an already archived habit
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits', habitId
    When method delete
    Then status 204

  Scenario: leaves the other habits untouched
    * def otherHabit = call read('classpath:karate/common/create-habit.feature')

    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id contains otherHabit.habitId

  Scenario: returns 404 for an unknown habit
    Given path 'habits', unknownId
    When method delete
    Then status 404

  Scenario: returns 404 when deleting twice
    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits', habitId
    When method delete
    Then status 404

  Scenario: rejects a malformed id
    Given path 'habits', 'pas-un-uuid'
    When method delete
    Then status 400
