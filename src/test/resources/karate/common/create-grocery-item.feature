@ignore
Feature: Creates a grocery item, reusable by other scenarios

  Scenario:
    * def groceryCategory = karate.get('groceryCategory', 'produce')
    * def groceryLabel = karate.get('groceryLabel', 'Tomates')

    Given url baseUrl
    And path 'grocery-items'
    And request { category: '#(groceryCategory)', label: '#(groceryLabel)' }
    When method post
    Then status 201
    * def groceryItemId = response.id
