@stats
Feature: Habit statistics

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def currentYear = parseInt(localDay(0).substring(0, 4))
    * def currentMonth = parseInt(localDay(0).substring(5, 7))
    * def createdHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Méditer' }
    * def habitId = createdHabit.habitId
    * def habitRow = function(stats) { return karate.jsonPath(stats, "$.habits[?(@.id=='" + habitId + "')]") }

  Scenario: counts the habit ticked today as a full day
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(0))' }

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match response.year == currentYear
    And match habitRow(response) == [{ id: '#(habitId)', name: 'Méditer', done: 1, possible: 1, rate: 100, currentStreak: 1, bestStreak: 1 }]

  Scenario: counts a habit not ticked today as a missed day
    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match habitRow(response) == [{ id: '#(habitId)', name: 'Méditer', done: 0, possible: 1, rate: 0, currentStreak: 0, bestStreak: 0 }]

  Scenario: counts the current streak up to today
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(0))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(1))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(2))' }

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match habitRow(response)[0] contains { currentStreak: 3, bestStreak: 3 }

  Scenario: keeps the streak alive while today is not ticked yet
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(1))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(2))' }

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match habitRow(response)[0] contains { done: 2, possible: 3, currentStreak: 2, bestStreak: 2 }

  Scenario: keeps the best streak when the current one is interrupted
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(1))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(2))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(4))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(5))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(6))' }

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match habitRow(response)[0] contains { currentStreak: 2, bestStreak: 3 }

  Scenario: resets the current streak after a missed day
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(2))' }

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match habitRow(response)[0] contains { currentStreak: 0, bestStreak: 1 }

  Scenario: ignores an unticked day in the streaks
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(0))' }
    Given path 'habits', habitId, 'entries', localDay(0)
    And request { done: false }
    When method put
    Then status 204

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match habitRow(response)[0] contains { done: 0, currentStreak: 0, bestStreak: 0 }

  Scenario: excludes an archived habit
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match habitRow(response) == []

  Scenario: has no possible day in a year that ended before the creation
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(0))' }

    Given path 'stats', 'habits'
    And param year = currentYear - 1
    When method get
    Then status 200
    And match habitRow(response)[0] contains { done: 0, possible: 0, rate: 0, currentStreak: 1, bestStreak: 1 }

  Scenario: counts the days ticked before the creation day
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(0))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(1))' }
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(2))' }

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match habitRow(response)[0] contains { done: 3, possible: 3, rate: 100, currentStreak: 3 }

  Scenario: has no possible day in a future year
    Given path 'stats', 'habits'
    And param year = currentYear + 1
    When method get
    Then status 200
    And match habitRow(response)[0] contains { done: 0, possible: 0, rate: 0 }
    And match response.monthlyRates[*].month == [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12]
    And match each response.monthlyRates contains { done: 0, possible: 0, rate: 0 }

  Scenario: adds the habit to the rate of the current month
    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match response.monthlyRates == '#[12]'
    And match response.monthlyRates[*].month == [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12]
    * def before = response.monthlyRates[currentMonth - 1]

    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(0))' }
    * def otherHabit = call read('classpath:karate/common/create-habit.feature')

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    * def after = response.monthlyRates[currentMonth - 1]
    And match after.done == before.done + 1
    And match after.possible == before.possible + 1
    And match after.rate == '#number'

  Scenario Outline: rejects year <year>
    Given path 'stats', 'habits'
    And param year = '<year>'
    When method get
    Then status 400

    Examples:
      | year |
      | 1999 |
      | 2101 |
      | abc  |

  Scenario: rejects a missing year
    Given path 'stats', 'habits'
    When method get
    Then status 400
