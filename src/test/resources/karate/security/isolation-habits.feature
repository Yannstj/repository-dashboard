@security
Feature: Habits, entries and statistics are private to each user

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def sharedPosition = uniquePosition()
    * def entryYear = uniqueYear()
    * def createdHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Privée', habitPosition: '#(sharedPosition)' }
    * def habitId = createdHabit.habitId

  Scenario: another user does not see the habit in the list
    * configure headers = bob
    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id !contains habitId

  Scenario: another user cannot rename the habit
    * configure headers = bob
    Given path 'habits', habitId, 'name'
    And request { name: 'Piratée' }
    When method put
    Then status 404

    * configure headers = alice
    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    * def found = karate.filter(response, function(habit) { return habit.id == habitId })
    And match found[*].name == ['Privée']

  Scenario: another user cannot archive the habit
    * configure headers = bob
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 404

    * configure headers = alice
    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id contains habitId

  Scenario: another user cannot delete the habit
    * configure headers = bob
    Given path 'habits', habitId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id contains habitId

  Scenario: another user cannot tick the habit
    * configure headers = bob
    Given path 'habits', habitId, 'entries', entryYear + '-03-15'
    And request { done: true }
    When method put
    Then status 404

  Scenario: ticks stay private
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(entryYear + "-03-15")' }

    Given path 'habits', 'entries'
    And param month = entryYear + '-03'
    When method get
    Then status 200
    And match response == [{ habitId: '#(habitId)', date: '#(entryYear + "-03-15")', done: true }]

    * configure headers = bob
    Given path 'habits', 'entries'
    And param month = entryYear + '-03'
    When method get
    Then status 200
    And match response == []

  Scenario: the same position is reusable by two users but not twice by one
    Given path 'habits'
    And request { name: 'Doublon', position: '#(sharedPosition)', category: 'tracker' }
    When method post
    Then status 409

    * configure headers = bob
    Given path 'habits'
    And request { name: 'Celle de Bob', position: '#(sharedPosition)', category: 'tracker' }
    When method post
    Then status 201

  Scenario: statistics only count the data of the user
    * def currentYear = parseInt(localDay(0).substring(0, 4))
    * call read('classpath:karate/common/tick-entry.feature') { habitId: '#(habitId)', entryDate: '#(localDay(0))' }
    # 2023 is used by no other feature (see stats/)
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '2023-05-01', bookRating: 5 }
    * call read('classpath:karate/common/create-media.feature') { mediaStatus: 'watched', mediaWatchedOn: '2023-05-01', mediaRating: 8 }

    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match karate.jsonPath(response, "$.habits[?(@.id=='" + habitId + "')]") == '#[1]'

    Given path 'stats', 'books'
    And param year = 2023
    When method get
    Then status 200
    And match response.total == 1

    Given path 'stats', 'media'
    And param year = 2023
    When method get
    Then status 200
    And match response.tvShows == 1

    * configure headers = bob
    Given path 'stats', 'habits'
    And param year = currentYear
    When method get
    Then status 200
    And match karate.jsonPath(response, "$.habits[?(@.id=='" + habitId + "')]") == '#[0]'

    Given path 'stats', 'books'
    And param year = 2023
    When method get
    Then status 200
    And match response.total == 0

    Given path 'stats', 'media'
    And param year = 2023
    When method get
    Then status 200
    And match response.tvShows == 0

  Scenario: statistics of the planner only count the tasks of the user
    * def weekStart = localMonday(0)
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)' }

    Given path 'stats', 'planner'
    When method get
    Then status 200
    And match response.weeks[7].total == '#? _ >= 1'

    # Bob only creates tasks in far-future weeks
    * configure headers = bob
    Given path 'stats', 'planner'
    When method get
    Then status 200
    And match response.weeks[7] == { weekStart: '#(weekStart)', total: 0, done: 0 }
