@meal-plan
Feature: Meal plan

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates a meal idea then finds it in the list
    * def createdMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealType: 'breakfast', mealName: 'Smoothie' }

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response contains { id: '#(createdMeal.mealIdeaId)', mealType: 'breakfast', name: 'Smoothie' }

  Scenario Outline: accepts type <mealType>
    Given path 'meal-ideas'
    And request { mealType: '<mealType>', name: 'Idée' }
    When method post
    Then status 201

    Examples:
      | mealType  |
      | breakfast |
      | lunch     |
      | dinner    |
      | snack     |

  Scenario: appends new ideas at the end of the list
    * def firstMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealName: 'Première' }
    * def secondMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealName: 'Seconde' }

    Given path 'meal-ideas'
    When method get
    Then status 200
    * def ownMeals = karate.jsonPath(response, "$[?(@.id=='" + firstMeal.mealIdeaId + "' || @.id=='" + secondMeal.mealIdeaId + "')]")
    And match ownMeals[*].name == ['Première', 'Seconde']

  Scenario: accepts an empty name
    * def createdMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealName: '' }

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response contains { id: '#(createdMeal.mealIdeaId)', mealType: 'dinner', name: '' }

  Scenario: renames an idea without changing its type
    * def createdMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealType: 'lunch' }

    Given path 'meal-ideas', createdMeal.mealIdeaId
    And request { name: 'Salade' }
    When method put
    Then status 204

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response contains { id: '#(createdMeal.mealIdeaId)', mealType: 'lunch', name: 'Salade' }

  Scenario: deletes a meal idea
    * def createdMeal = call read('classpath:karate/common/create-meal-idea.feature')

    Given path 'meal-ideas', createdMeal.mealIdeaId
    When method delete
    Then status 204

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response[*].id !contains createdMeal.mealIdeaId

  Scenario: rejects a name longer than 200 characters
    * def tooLongName = 'x'.repeat(201)

    Given path 'meal-ideas'
    And request { mealType: 'dinner', name: '#(tooLongName)' }
    When method post
    Then status 400
    And match response.detail == 'Name must not exceed 200 characters'

  Scenario: rejects an unknown type
    Given path 'meal-ideas'
    And request { mealType: 'brunch', name: 'Idée' }
    When method post
    Then status 400
    And match response.detail == 'Unknown meal type: brunch'

  Scenario: rejects a request without type or name
    Given path 'meal-ideas'
    And request { name: 'Idée' }
    When method post
    Then status 400

    Given path 'meal-ideas'
    And request { mealType: 'dinner' }
    When method post
    Then status 400

  Scenario: returns 404 for an unknown idea
    Given path 'meal-ideas', unknownId
    And request { name: 'Idée' }
    When method put
    Then status 404

    Given path 'meal-ideas', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'meal-ideas', 'pas-un-uuid'
    When method delete
    Then status 400
