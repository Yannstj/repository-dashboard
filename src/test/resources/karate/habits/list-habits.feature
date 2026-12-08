@habits
Feature: Liste des habitudes actives

  Background:
    * url baseUrl

  Scenario: trie les habitudes par position
    * def firstPosition = uniquePosition()
    * def secondPosition = firstPosition + 1
    * def laterHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Plus tard', habitPosition: '#(secondPosition)' }
    * def earlierHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Avant', habitPosition: '#(firstPosition)' }

    Given path 'habits'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + laterHabit.habitId + "' || @.id=='" + earlierHabit.habitId + "')]")
    And match ownHabits[*].name == ['Avant', 'Plus tard']

  Scenario: exclut les habitudes archivées
    * def keptHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Gardée' }
    * def archivedHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Archivée' }

    Given path 'habits', archivedHabit.habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits'
    When method get
    Then status 200
    And match response[*].id contains keptHabit.habitId
    And match response[*].id !contains archivedHabit.habitId
