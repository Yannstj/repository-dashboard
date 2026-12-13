@ignore
Feature: Création d'un article de courses, réutilisable par les autres scénarios

  Scenario:
    * def groceryCategory = karate.get('groceryCategory', 'produce')
    * def groceryLabel = karate.get('groceryLabel', 'Tomates')

    Given url baseUrl
    And path 'grocery-items'
    And request { category: '#(groceryCategory)', label: '#(groceryLabel)' }
    When method post
    Then status 201
    * def groceryItemId = response.id
