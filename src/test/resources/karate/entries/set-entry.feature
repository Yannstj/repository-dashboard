@entries
Feature: Cocher ou décocher une habitude pour un jour

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def createdHabit = call read('classpath:karate/common/create-habit.feature')
    * def habitId = createdHabit.habitId
    * def entryYear = uniqueYear()
    * def entryDate = entryYear + '-12-08'
    * def entryMonth = entryYear + '-12'

  Scenario: coche un jour, visible dans le mois
    Given path 'habits', habitId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 204

    Given path 'habits', 'entries'
    And param month = entryMonth
    When method get
    Then status 200
    And match response == [{ habitId: '#(habitId)', date: '#(entryDate)', done: true }]

  Scenario: décoche le même jour sans créer de doublon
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

  Scenario: enregistre directement un jour non fait
    Given path 'habits', habitId, 'entries', entryDate
    And request { done: false }
    When method put
    Then status 204

    Given path 'habits', 'entries'
    And param month = entryMonth
    When method get
    Then status 200
    And match response == [{ habitId: '#(habitId)', date: '#(entryDate)', done: false }]

  Scenario: refuse une habitude inconnue
    Given path 'habits', unknownId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 404
    And match response.detail == 'Habit not found: ' + unknownId

  Scenario: refuse une date invalide
    Given path 'habits', habitId, 'entries', 'pas-une-date'
    And request { done: true }
    When method put
    Then status 400

  Scenario: refuse un identifiant qui n'est pas un UUID
    Given path 'habits', 'pas-un-uuid', 'entries', entryDate
    And request { done: true }
    When method put
    Then status 400

  Scenario: refuse une requête sans l'état du jour
    Given path 'habits', habitId, 'entries', entryDate
    And request {}
    When method put
    Then status 400

  Scenario: refuse de cocher une habitude archivée
    Given path 'habits', habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits', habitId, 'entries', entryDate
    And request { done: true }
    When method put
    Then status 409
    And match response.detail == 'Habit is archived: ' + habitId
