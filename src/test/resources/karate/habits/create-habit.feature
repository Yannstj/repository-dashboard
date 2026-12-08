@habits
Feature: Création d'une habitude

  Background:
    * url baseUrl

  Scenario: crée une habitude et la retrouve dans la liste
    * def habitPosition = uniquePosition()

    Given path 'habits'
    And request { name: 'Sport', position: '#(habitPosition)' }
    When method post
    Then status 201
    And match response == { id: '#uuid' }
    * def habitId = response.id

    Given path 'habits'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + habitId + "')]")
    And match ownHabits == [{ id: '#(habitId)', name: 'Sport', position: '#(habitPosition)' }]

  Scenario: retire les espaces autour du nom
    * def createdHabit = call read('classpath:karate/common/create-habit.feature') { habitName: '  Lire  ' }

    Given path 'habits'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + createdHabit.habitId + "')]")
    And match ownHabits[0].name == 'Lire'

  Scenario: accepte un nom de 50 caractères
    * def fiftyCharactersName = '12345678901234567890123456789012345678901234567890'
    Given path 'habits'
    And request { name: '#(fiftyCharactersName)', position: '#(uniquePosition())' }
    When method post
    Then status 201

  Scenario: refuse un nom de 51 caractères
    * def fiftyOneCharactersName = '123456789012345678901234567890123456789012345678901'
    Given path 'habits'
    And request { name: '#(fiftyOneCharactersName)', position: '#(uniquePosition())' }
    When method post
    Then status 400
    And match response.detail == 'Habit name must not exceed 50 characters'

  Scenario: refuse un nom composé d'espaces
    Given path 'habits'
    And request { name: '   ', position: '#(uniquePosition())' }
    When method post
    Then status 400
    And match response.detail == 'Habit name must not be blank'

  Scenario: refuse une requête sans nom
    Given path 'habits'
    And request { position: '#(uniquePosition())' }
    When method post
    Then status 400

  Scenario: refuse une position qui n'est pas un nombre
    Given path 'habits'
    And request { name: 'Sport', position: 'abc' }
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
    And request { name: 'Autre', position: '#(takenPosition)' }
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
    And request { name: 'Remplaçante', position: '#(releasedPosition)' }
    When method post
    Then status 201
