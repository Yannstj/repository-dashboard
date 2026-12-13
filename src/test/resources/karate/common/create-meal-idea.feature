@ignore
Feature: Creates a meal idea, reusable by other scenarios

  Scenario:
    * def mealType = karate.get('mealType', 'dinner')
    * def mealName = karate.get('mealName', 'Gratin de pâtes')

    Given url baseUrl
    And path 'meal-ideas'
    And request { mealType: '#(mealType)', name: '#(mealName)' }
    When method post
    Then status 201
    * def mealIdeaId = response.id
