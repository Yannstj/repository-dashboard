@entries
Feature: Entries of a month

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def entryYear = uniqueYear()

  Scenario: returns only the days of the requested month, sorted by date, boundaries included
    * def createdHabit = call read('classpath:karate/common/create-habit.feature')
    * def habitId = createdHabit.habitId
    * def followingYear = entryYear + 1
    # Karate pitfall: in a [...] literal, an expression is only evaluated through '#(...)'
    * def entryDates = ['#(entryYear + "-12-31")', '#(entryYear + "-12-01")', '#(entryYear + "-11-30")', '#(followingYear + "-01-01")']
    # call on an array: the called feature runs once per element
    * def entriesToTick = karate.map(entryDates, function(entryDate) { return { habitId: habitId, entryDate: entryDate } })
    * call read('classpath:karate/common/tick-entry.feature') entriesToTick

    Given path 'habits', 'entries'
    And param month = entryYear + '-12'
    When method get
    Then status 200
    And match response[*].date == ['#(entryYear + "-12-01")', '#(entryYear + "-12-31")']

  Scenario: returns an empty list for a month without data
    Given path 'habits', 'entries'
    And param month = entryYear + '-06'
    When method get
    Then status 200
    And match response == []

  Scenario Outline: rejects an invalid month: <invalidMonth>
    Given path 'habits', 'entries'
    And param month = '<invalidMonth>'
    When method get
    Then status 400

    Examples:
      | invalidMonth |
      | decembre     |
      | 2026-13      |
      | 2026-1       |

  Scenario: rejects a missing month parameter
    Given path 'habits', 'entries'
    When method get
    Then status 400
