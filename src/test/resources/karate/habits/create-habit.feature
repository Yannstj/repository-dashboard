@habits
Feature: Création d'une habitude

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée une habitude et la retrouve dans la liste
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

  Scenario: retire les espaces autour du nom
    * def createdHabit = call read('classpath:karate/common/create-habit.feature') { habitName: '  Lire  ' }

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + createdHabit.habitId + "')]")
    And match ownHabits[0].name == 'Lire'

  Scenario: accepte un nom de 50 caractères
    * def fiftyCharactersName = '12345678901234567890123456789012345678901234567890'
    Given path 'habits'
    And request { name: '#(fiftyCharactersName)', position: '#(uniquePosition())', category: 'tracker' }
    When method post
    Then status 201

  Scenario: refuse un nom de 51 caractères
    * def fiftyOneCharactersName = '123456789012345678901234567890123456789012345678901'
    Given path 'habits'
    And request { name: '#(fiftyOneCharactersName)', position: '#(uniquePosition())', category: 'tracker' }
    When method post
    Then status 400
    And match response.detail == 'Habit name must not exceed 50 characters'

  Scenario: refuse un nom composé d'espaces
    Given path 'habits'
    And request { name: '   ', position: '#(uniquePosition())', category: 'tracker' }
    When method post
    Then status 400
    And match response.detail == 'Habit name must not be blank'

  Scenario: refuse une requête sans nom
    Given path 'habits'
    And request { position: '#(uniquePosition())', category: 'tracker' }
    When method post
    Then status 400

  Scenario: refuse une position qui n'est pas un nombre
    Given path 'habits'
    And request { name: 'Sport', position: 'abc', category: 'tracker' }
    When method post
    Then status 400

  Scenario: refuse un corps de requête mal formé
    Given path 'habits'
    And header Content-Type = 'application/json'
    And request '{ not json'
    When method post
    Then status 400

  Scenario: refuse une position déjà prise par une habitude active
    * def takenPosition = uniquePosition()
    * call read('classpath:karate/common/create-habit.feature') { habitPosition: '#(takenPosition)' }

    Given path 'habits'
    And request { name: 'Autre', position: '#(takenPosition)', category: 'tracker' }
    When method post
    Then status 409
    And match response.detail == 'Position already taken by an active habit: ' + takenPosition

  Scenario: une habitude archivée libère sa position
    * def releasedPosition = uniquePosition()
    * def archivedHabit = call read('classpath:karate/common/create-habit.feature') { habitPosition: '#(releasedPosition)' }

    Given path 'habits', archivedHabit.habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits'
    And request { name: 'Remplaçante', position: '#(releasedPosition)', category: 'tracker' }
    When method post
    Then status 201

  Scenario: refuse une requête sans catégorie
    Given path 'habits'
    And request { name: 'Sport', position: '#(uniquePosition())' }
    When method post
    Then status 400

  Scenario: refuse une catégorie inconnue
    Given path 'habits'
    And request { name: 'Sport', position: '#(uniquePosition())', category: 'weekly' }
    When method post
    Then status 400
    And match response.detail == 'Unknown habit category: weekly'

  Scenario Outline: accepte la catégorie <category>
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

  Scenario: une même position peut exister dans deux catégories
    * def sharedPosition = uniquePosition()
    * call read('classpath:karate/common/create-habit.feature') { habitPosition: '#(sharedPosition)', habitCategory: 'morning' }

    Given path 'habits'
    And request { name: 'Soir', position: '#(sharedPosition)', category: 'evening' }
    When method post
    Then status 201

  Scenario Outline: refuse une position <position>
    Given path 'habits'
    And request { name: 'Sport', position: <position>, category: 'tracker' }
    When method post
    Then status 400

    Examples:
      | position |
      | 0        |
      | -1       |

  Scenario: refuse une requête sans position
    Given path 'habits'
    And request { name: 'Sport', category: 'tracker' }
    When method post
    Then status 400
