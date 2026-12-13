@ignore
Feature: Création d'une recette, réutilisable par les autres scénarios

  Scenario:
    * def recipeTitle = karate.get('recipeTitle', 'Gnocchis au pesto')
    * def recipeMealType = karate.get('recipeMealType', 'dinner')
    * def recipeImageUrl = karate.get('recipeImageUrl', 'https://exemple.fr/gnocchis.jpg')
    * def recipeIngredients = karate.get('recipeIngredients', 'Gnocchis\nPesto')
    * def recipeInstructions = karate.get('recipeInstructions', 'Cuire puis mélanger')

    Given url baseUrl
    And path 'recipes'
    And request { title: '#(recipeTitle)', mealType: '#(recipeMealType)', imageUrl: '#(recipeImageUrl)', ingredients: '#(recipeIngredients)', instructions: '#(recipeInstructions)' }
    When method post
    Then status 201
    * def recipeId = response.id
