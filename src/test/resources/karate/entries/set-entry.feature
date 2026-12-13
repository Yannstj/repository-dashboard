@entries
Feature: Tick or untick a habit for a day

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def createdHabit = call read('classpath:karate/common/create-habit.feature')
    * def habitId = createdHabit.habitId
    * def entryYear = uniqueYear()
    * def entryDate = entryYear + '-12-08'
    * def entryMonth = entryYear + '-12'

  Scenario: ticks a day, visible in the month
    Given path 'habits', habitId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 204

    Given path 'habits', 'entries'
    And param month = entryMonth
    When method get
    Then status 200
    And match response == [{ habitId: '#(habitId)', date: '#(entryDate)', done: true }]

  Scenario: unticks the same day without creating a duplicate
    Given path 'habits', habitId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 204

    Given path 'habits', habitId, 'entries', entryDate
    And request { done: false }
    When method put
    Then status 204

    Given path 'habits', 'entries'
    And param month = entryMonth
    When method get
    Then status 200
    And match response == [{ habitId: '#(habitId)', date: '#(entryDate)', done: false }]

  Scenario: directly saves an undone day
    Given path 'habits', habitId, 'entries', entryDate
    And request { done: false }
    When method put
    Then status 204

    Given path 'habits', 'entries'
    And param month = entryMonth
    When method get
    Then status 200
    And match response == [{ habitId: '#(habitId)', date: '#(entryDate)', done: false }]

  Scenario: rejects an unknown habit
    Given path 'habits', unknownId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 404
    And match response.detail == 'Habit not found: ' + unknownId

  Scenario: rejects an invalid date
    Given path 'habits', habitId, 'entries', 'pas-une-date'
    And request { done: true }
    When method put
    Then status 400

  Scenario: rejects an id that is not a UUID
    Given path 'habits', 'pas-un-uuid', 'entries', entryDate
    And request { done: true }
    When method put
    Then status 400

  Scenario: rejects a request without the day status
    Given path 'habits', habitId, 'entries', entryDate
    And request {}
    When method put
    Then status 400

  Scenario: refuses to tick an archived habit
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits', habitId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 409
    And match response.detail == 'Habit is archived: ' + habitId
