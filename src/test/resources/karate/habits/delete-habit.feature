@habits
Feature: Suppression définitive d'une habitude

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def createdHabit = call read('classpath:karate/common/create-habit.feature')
    * def habitId = createdHabit.habitId

  Scenario: supprime l'habitude de la liste
    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id !contains habitId

  Scenario: supprime aussi son historique de coches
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

  Scenario: libère sa position
    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits'
    And request { name: 'Remplaçante', position: '#(createdHabit.habitPosition)', category: 'tracker' }
    When method post
    Then status 201

  Scenario: supprime aussi une habitude déjà archivée
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits', habitId
    When method delete
    Then status 204

  Scenario: ne touche pas aux autres habitudes
    * def otherHabit = call read('classpath:karate/common/create-habit.feature')

    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id contains otherHabit.habitId

  Scenario: renvoie 404 pour une habitude inconnue
    Given path 'habits', unknownHabitId
    When method delete
    Then status 404

  Scenario: renvoie 404 quand on supprime deux fois
    Given path 'habits', habitId
    When method delete
    Then status 204

    Given path 'habits', habitId
    When method delete
    Then status 404

  Scenario: refuse un identifiant mal formé
    Given path 'habits', 'pas-un-uuid'
    When method delete
    Then status 400
