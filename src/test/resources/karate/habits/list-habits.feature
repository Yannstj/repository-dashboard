@habits
Feature: List of active habits

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: sorts habits by position
    * def firstPosition = uniquePosition()
    * def secondPosition = firstPosition + 1
    * def laterHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Plus tard', habitPosition: '#(secondPosition)' }
    * def earlierHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Avant', habitPosition: '#(firstPosition)' }

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    * def ownHabits = karate.jsonPath(response, "$[?(@.id=='" + laterHabit.habitId + "' || @.id=='" + earlierHabit.habitId + "')]")
    And match ownHabits[*].name == ['Avant', 'Plus tard']

  Scenario: excludes archived habits
    * def keptHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Gardée' }
    * def archivedHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Archivée' }

    Given path 'habits', archivedHabit.habitId, 'archive'
    When method post
    Then status 204

    Given path 'habits'
    And param category = 'tracker'
    When method get
    Then status 200
    And match response[*].id contains keptHabit.habitId
    And match response[*].id !contains archivedHabit.habitId

  Scenario: returns only the habits of the requested category
    * def morningHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Matin', habitCategory: 'morning' }
    * def eveningHabit = call read('classpath:karate/common/create-habit.feature') { habitName: 'Soir', habitCategory: 'evening' }

    Given path 'habits'
    And param category = 'morning'
    When method get
    Then status 200
    And match response[*].id contains morningHabit.habitId
    And match response[*].id !contains eveningHabit.habitId
    And match each response contains { category: 'morning' }

  Scenario: rejects a list without a category
    Given path 'habits'
    When method get
    Then status 400

  Scenario: rejects an unknown category
    Given path 'habits'
    And param category = 'weekly'
    When method get
    Then status 400
    And match response.detail == 'Unknown habit category: weekly'
