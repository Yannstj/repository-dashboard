@recipes
Feature: Recettes

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée une recette puis la relit en entier
    * def createdRecipe = call read('classpath:karate/common/create-recipe.feature') { recipeTitle: 'Smoothie', recipeMealType: 'breakfast', recipeImageUrl: 'https://exemple.fr/smoothie.jpg', recipeIngredients: 'Fraises\nBanane', recipeInstructions: 'Mixer' }

    Given path 'recipes', createdRecipe.recipeId
    When method get
    Then status 200
    And match response == { id: '#(createdRecipe.recipeId)', title: 'Smoothie', mealType: 'breakfast', imageUrl: 'https://exemple.fr/smoothie.jpg', ingredients: 'Fraises\nBanane', instructions: 'Mixer' }

  Scenario: la liste ne contient ni les ingrédients ni les étapes
    * def createdRecipe = call read('classpath:karate/common/create-recipe.feature') { recipeTitle: 'Gratin', recipeMealType: 'dinner' }

    Given path 'recipes'
    When method get
    Then status 200
    And match response contains { id: '#(createdRecipe.recipeId)', title: 'Gratin', mealType: 'dinner', imageUrl: 'https://exemple.fr/gnocchis.jpg' }
    And match each response !contains { ingredients: '#notnull' }

  Scenario: utilise des valeurs vides par défaut
    Given path 'recipes'
    And request { title: 'Minimale', mealType: 'snack' }
    When method post
    Then status 201
    * def recipeId = response.id

    Given path 'recipes', recipeId
    When method get
    Then status 200
    And match response == { id: '#(recipeId)', title: 'Minimale', mealType: 'snack', imageUrl: '', ingredients: '', instructions: '' }

  Scenario Outline: accepte le type <mealType>
    Given path 'recipes'
    And request { title: 'Recette', mealType: '<mealType>' }
    When method post
    Then status 201

    Examples:
      | mealType  |
      | breakfast |
      | lunch     |
      | dinner    |
      | snack     |

  Scenario: ajoute les nouvelles recettes en fin de liste
    * def firstRecipe = call read('classpath:karate/common/create-recipe.feature') { recipeTitle: 'Première' }
    * def secondRecipe = call read('classpath:karate/common/create-recipe.feature') { recipeTitle: 'Seconde' }

    Given path 'recipes'
    When method get
    Then status 200
    * def ownRecipes = karate.jsonPath(response, "$[?(@.id=='" + firstRecipe.recipeId + "' || @.id=='" + secondRecipe.recipeId + "')]")
    And match ownRecipes[*].title == ['Première', 'Seconde']

  Scenario: modifie tous les champs sans changer la place
    * def firstRecipe = call read('classpath:karate/common/create-recipe.feature') { recipeTitle: 'Avant' }
    * def secondRecipe = call read('classpath:karate/common/create-recipe.feature') { recipeTitle: 'Après' }

    Given path 'recipes', firstRecipe.recipeId
    And request { title: 'Modifiée', mealType: 'lunch', imageUrl: '', ingredients: 'Riz', instructions: 'Cuire' }
    When method put
    Then status 204

    Given path 'recipes', firstRecipe.recipeId
    When method get
    Then status 200
    And match response == { id: '#(firstRecipe.recipeId)', title: 'Modifiée', mealType: 'lunch', imageUrl: '', ingredients: 'Riz', instructions: 'Cuire' }

    Given path 'recipes'
    When method get
    Then status 200
    * def ownRecipes = karate.jsonPath(response, "$[?(@.id=='" + firstRecipe.recipeId + "' || @.id=='" + secondRecipe.recipeId + "')]")
    And match ownRecipes[*].id == ['#(firstRecipe.recipeId)', '#(secondRecipe.recipeId)']

  Scenario: supprime une recette
    * def createdRecipe = call read('classpath:karate/common/create-recipe.feature')

    Given path 'recipes', createdRecipe.recipeId
    When method delete
    Then status 204

    Given path 'recipes', createdRecipe.recipeId
    When method get
    Then status 404

  Scenario: refuse un titre de plus de 200 caractères
    * def tooLongTitle = 'x'.repeat(201)

    Given path 'recipes'
    And request { title: '#(tooLongTitle)', mealType: 'dinner' }
    When method post
    Then status 400
    And match response.detail == 'Title must not exceed 200 characters'

  Scenario: refuse des ingrédients ou des étapes trop longs
    * def tooLongIngredients = 'x'.repeat(5001)
    * def tooLongInstructions = 'x'.repeat(20001)

    Given path 'recipes'
    And request { title: 'Recette', mealType: 'dinner', ingredients: '#(tooLongIngredients)' }
    When method post
    Then status 400
    And match response.detail == 'Ingredients must not exceed 5000 characters'

    Given path 'recipes'
    And request { title: 'Recette', mealType: 'dinner', instructions: '#(tooLongInstructions)' }
    When method post
    Then status 400
    And match response.detail == 'Instructions must not exceed 20000 characters'

  Scenario: refuse une adresse d'image qui n'est pas en http(s)
    Given path 'recipes'
    And request { title: 'Recette', mealType: 'dinner', imageUrl: 'ftp://exemple.fr/a.jpg' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must start with http:// or https://'

  Scenario: refuse un type inconnu
    Given path 'recipes'
    And request { title: 'Recette', mealType: 'brunch' }
    When method post
    Then status 400
    And match response.detail == 'Unknown meal type: brunch'

  Scenario: refuse une requête sans titre ou sans type
    Given path 'recipes'
    And request { mealType: 'dinner' }
    When method post
    Then status 400

    Given path 'recipes'
    And request { title: 'Recette' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour une recette inconnue
    Given path 'recipes', unknownId
    When method get
    Then status 404

    Given path 'recipes', unknownId
    And request { title: 'Recette', mealType: 'dinner' }
    When method put
    Then status 404

    Given path 'recipes', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'recipes', 'pas-un-uuid'
    When method get
    Then status 400
