@priority-habits
Feature: Priority habits

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates a priority habit then finds it in the list
    * def createdHabit = call read('classpath:karate/common/create-priority-habit.feature') { priorityEmoji: '🏃', priorityText: 'Courir 3 fois' }

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response contains { id: '#(createdHabit.priorityId)', emoji: '🏃', text: 'Courir 3 fois' }

  Scenario: appends new habits at the end of the list
    * def firstHabit = call read('classpath:karate/common/create-priority-habit.feature') { priorityText: 'Première' }
    * def secondHabit = call read('classpath:karate/common/create-priority-habit.feature') { priorityText: 'Seconde' }

    Given path 'priority-habits'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + firstHabit.priorityId + "' || @.id=='" + secondHabit.priorityId + "')]")
    And match ownHabits[*].text == ['Première', 'Seconde']

  Scenario: accepts an empty text
    * def createdHabit = call read('classpath:karate/common/create-priority-habit.feature') { priorityText: '' }

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response contains { id: '#(createdHabit.priorityId)', emoji: '📖', text: '' }

  Scenario: updates the emoji and text
    * def createdHabit = call read('classpath:karate/common/create-priority-habit.feature')

    Given path 'priority-habits', createdHabit.priorityId
    And request { emoji: '💻', text: 'Coder 2 heures' }
    When method put
    Then status 204

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response contains { id: '#(createdHabit.priorityId)', emoji: '💻', text: 'Coder 2 heures' }

  Scenario: deletes a priority habit
    * def createdHabit = call read('classpath:karate/common/create-priority-habit.feature')

    Given path 'priority-habits', createdHabit.priorityId
    When method delete
    Then status 204

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response[*].id !contains createdHabit.priorityId

  Scenario: rejects an empty or too long emoji
    Given path 'priority-habits'
    And request { emoji: '', text: 'Lire' }
    When method post
    Then status 400

    * def tooLongEmoji = 'x'.repeat(17)
    Given path 'priority-habits'
    And request { emoji: '#(tooLongEmoji)', text: 'Lire' }
    When method post
    Then status 400

  Scenario: rejects a text longer than 200 characters
    * def tooLongText = 'x'.repeat(201)

    Given path 'priority-habits'
    And request { emoji: '📖', text: '#(tooLongText)' }
    When method post
    Then status 400

  Scenario: rejects a request without emoji or text
    Given path 'priority-habits'
    And request { text: 'Lire' }
    When method post
    Then status 400

    Given path 'priority-habits'
    And request { emoji: '📖' }
    When method post
    Then status 400

  Scenario: returns 404 for an unknown priority habit
    Given path 'priority-habits', unknownId
    And request { emoji: '📖', text: 'Fantôme' }
    When method put
    Then status 404

    Given path 'priority-habits', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'priority-habits', 'pas-un-uuid'
    When method delete
    Then status 400
