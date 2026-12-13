@habits
Feature: Habit creation

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates a habit and finds it in the list
    * def habitPosition = uniquePosition()

    Given path 'habits'
    And request { name: 'Sport', position: '#(habitPosition)', category: 'tracker' }
    When method post
    Then status 201
    And match response == { id: '#uuid' }
    * def habitId = response.id

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + habitId + "')]")
    And match ownHabits == [{ id: '#(habitId)', name: 'Sport', position: '#(habitPosition)', category: 'tracker' }]

  Scenario: trims the spaces around the name
    * def createdHabit = call read('classpath:karate/common/create-habit.feature') { habitName: '  Lire  ' }

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + createdHabit.habitId + "')]")
    And match ownHabits[0].name == 'Lire'

  Scenario: accepts a 50-character name
    * def fiftyCharactersName = '12345678901234567890123456789012345678901234567890'
    Given path 'habits'
    And request { name: '#(fiftyCharactersName)', position: '#(uniquePosition())', category: 'tracker' }
    When method post
    Then status 201

  Scenario: rejects a 51-character name
    * def fiftyOneCharactersName = '123456789012345678901234567890123456789012345678901'
    Given path 'habits'
    And request { name: '#(fiftyOneCharactersName)', position: '#(uniquePosition())', category: 'tracker' }
    When method post
    Then status 400
    And match response.detail == 'Habit name must not exceed 50 characters'

  Scenario: rejects a name made of spaces
    Given path 'habits'
    And request { name: '   ', position: '#(uniquePosition())', category: 'tracker' }
    When method post
    Then status 400
    And match response.detail == 'Habit name must not be blank'

  Scenario: rejects a request without a name
    Given path 'habits'
    And request { position: '#(uniquePosition())', category: 'tracker' }
    When method post
    Then status 400

  Scenario: rejects a position that is not a number
    Given path 'habits'
    And request { name: 'Sport', position: 'abc', category: 'tracker' }
    When method post
    Then status 400

  Scenario: rejects a malformed request body
    Given path 'habits'
    And header Content-Type = 'application/json'
    And request '{ not json'
    When method post
    Then status 400

  Scenario: rejects a position already taken by an active habit
    * def takenPosition = uniquePosition()
    * call read('classpath:karate/common/create-habit.feature') { habitPosition: '#(takenPosition)' }

    Given path 'habits'
    And request { name: 'Autre', position: '#(takenPosition)', category: 'tracker' }
    When method post
    Then status 409
    And match response.detail == 'Position already taken by an active habit: ' + takenPosition

  Scenario: an archived habit frees its position
    * def releasedPosition = uniquePosition()
    * def archivedHabit = call read('classpath:karate/common/create-habit.feature') { habitPosition: '#(releasedPosition)' }

    Given path 'habits', archivedHabit.habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits'
    And request { name: 'Remplaçante', position: '#(releasedPosition)', category: 'tracker' }
    When method post
    Then status 201

  Scenario: rejects a request without a category
    Given path 'habits'
    And request { name: 'Sport', position: '#(uniquePosition())' }
    When method post
    Then status 400

  Scenario: rejects an unknown category
    Given path 'habits'
    And request { name: 'Sport', position: '#(uniquePosition())', category: 'weekly' }
    When method post
    Then status 400
    And match response.detail == 'Unknown habit category: weekly'

  Scenario Outline: accepts category <category>
    Given path 'habits'
    And request { name: 'Sport', position: '#(uniquePosition())', category: '<category>' }
    When method post
    Then status 201

    Examples:
      | category   |
      | tracker    |
      | morning    |
      | afternoon  |
      | evening    |
      | self_care  |
      | supplement |

  Scenario: the same position can exist in two categories
    * def sharedPosition = uniquePosition()
    * call read('classpath:karate/common/create-habit.feature') { habitPosition: '#(sharedPosition)', habitCategory: 'morning' }

    Given path 'habits'
    And request { name: 'Soir', position: '#(sharedPosition)', category: 'evening' }
    When method post
    Then status 201

  Scenario Outline: rejects position <position>
    Given path 'habits'
    And request { name: 'Sport', position: <position>, category: 'tracker' }
    When method post
    Then status 400

    Examples:
      | position |
      | 0        |
      | -1       |

  Scenario: rejects a request without a position
    Given path 'habits'
    And request { name: 'Sport', category: 'tracker' }
    When method post
    Then status 400
