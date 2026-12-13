@priority-habits
Feature: Habitudes prioritaires

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée une habitude prioritaire puis la retrouve dans la liste
    * def createdHabit = call read('classpath:karate/common/create-priority-habit.feature') { priorityEmoji: '🏃', priorityText: 'Courir 3 fois' }

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response contains { id: '#(createdHabit.priorityId)', emoji: '🏃', text: 'Courir 3 fois' }

  Scenario: ajoute les nouvelles habitudes en fin de liste
    * def firstHabit = call read('classpath:karate/common/create-priority-habit.feature') { priorityText: 'Première' }
    * def secondHabit = call read('classpath:karate/common/create-priority-habit.feature') { priorityText: 'Seconde' }

    Given path 'priority-habits'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + firstHabit.priorityId + "' || @.id=='" + secondHabit.priorityId + "')]")
    And match ownHabits[*].text == ['Première', 'Seconde']

  Scenario: accepte un texte vide
    * def createdHabit = call read('classpath:karate/common/create-priority-habit.feature') { priorityText: '' }

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response contains { id: '#(createdHabit.priorityId)', emoji: '📖', text: '' }

  Scenario: modifie l'emoji et le texte
    * def createdHabit = call read('classpath:karate/common/create-priority-habit.feature')

    Given path 'priority-habits', createdHabit.priorityId
    And request { emoji: '💻', text: 'Coder 2 heures' }
    When method put
    Then status 204

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response contains { id: '#(createdHabit.priorityId)', emoji: '💻', text: 'Coder 2 heures' }

  Scenario: supprime une habitude prioritaire
    * def createdHabit = call read('classpath:karate/common/create-priority-habit.feature')

    Given path 'priority-habits', createdHabit.priorityId
    When method delete
    Then status 204

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response[*].id !contains createdHabit.priorityId

  Scenario: refuse un emoji vide ou trop long
    Given path 'priority-habits'
    And request { emoji: '', text: 'Lire' }
    When method post
    Then status 400

    * def tooLongEmoji = 'x'.repeat(17)
    Given path 'priority-habits'
    And request { emoji: '#(tooLongEmoji)', text: 'Lire' }
    When method post
    Then status 400

  Scenario: refuse un texte de plus de 200 caractères
    * def tooLongText = 'x'.repeat(201)

    Given path 'priority-habits'
    And request { emoji: '📖', text: '#(tooLongText)' }
    When method post
    Then status 400

  Scenario: refuse une requête sans emoji ou sans texte
    Given path 'priority-habits'
    And request { text: 'Lire' }
    When method post
    Then status 400

    Given path 'priority-habits'
    And request { emoji: '📖' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour une habitude prioritaire inconnue
    Given path 'priority-habits', unknownId
    And request { emoji: '📖', text: 'Fantôme' }
    When method put
    Then status 404

    Given path 'priority-habits', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'priority-habits', 'pas-un-uuid'
    When method delete
    Then status 400
