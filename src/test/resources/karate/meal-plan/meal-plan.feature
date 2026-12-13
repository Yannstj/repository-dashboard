@meal-plan
Feature: Plan de repas

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée une idée de repas puis la retrouve dans la liste
    * def createdMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealType: 'breakfast', mealName: 'Smoothie' }

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response contains { id: '#(createdMeal.mealIdeaId)', mealType: 'breakfast', name: 'Smoothie' }

  Scenario Outline: accepte le type <mealType>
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

  Scenario: ajoute les nouvelles idées en fin de liste
    * def firstMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealName: 'Première' }
    * def secondMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealName: 'Seconde' }

    Given path 'meal-ideas'
    When method get
    Then status 200
    * def ownMeals = karate.jsonPath(response, "$[?(@.id=='" + firstMeal.mealIdeaId + "' || @.id=='" + secondMeal.mealIdeaId + "')]")
    And match ownMeals[*].name == ['Première', 'Seconde']

  Scenario: accepte un nom vide
    * def createdMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealName: '' }

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response contains { id: '#(createdMeal.mealIdeaId)', mealType: 'dinner', name: '' }

  Scenario: renomme une idée sans changer son type
    * def createdMeal = call read('classpath:karate/common/create-meal-idea.feature') { mealType: 'lunch' }

    Given path 'meal-ideas', createdMeal.mealIdeaId
    And request { name: 'Salade' }
    When method put
    Then status 204

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response contains { id: '#(createdMeal.mealIdeaId)', mealType: 'lunch', name: 'Salade' }

  Scenario: supprime une idée de repas
    * def createdMeal = call read('classpath:karate/common/create-meal-idea.feature')

    Given path 'meal-ideas', createdMeal.mealIdeaId
    When method delete
    Then status 204

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response[*].id !contains createdMeal.mealIdeaId

  Scenario: refuse un nom de plus de 200 caractères
    * def tooLongName = 'x'.repeat(201)

    Given path 'meal-ideas'
    And request { mealType: 'dinner', name: '#(tooLongName)' }
    When method post
    Then status 400
    And match response.detail == 'Name must not exceed 200 characters'

  Scenario: refuse un type inconnu
    Given path 'meal-ideas'
    And request { mealType: 'brunch', name: 'Idée' }
    When method post
    Then status 400
    And match response.detail == 'Unknown meal type: brunch'

  Scenario: refuse une requête sans type ou sans nom
    Given path 'meal-ideas'
    And request { name: 'Idée' }
    When method post
    Then status 400

    Given path 'meal-ideas'
    And request { mealType: 'dinner' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour une idée inconnue
    Given path 'meal-ideas', unknownId
    And request { name: 'Idée' }
    When method put
    Then status 404

    Given path 'meal-ideas', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'meal-ideas', 'pas-un-uuid'
    When method delete
    Then status 400
