@groceries
Feature: Liste de courses

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée un article non coché puis le retrouve dans la liste
    * def createdItem = call read('classpath:karate/common/create-grocery-item.feature') { groceryCategory: 'drinks', groceryLabel: 'Café' }

    Given path 'grocery-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.groceryItemId)', category: 'drinks', label: 'Café', done: false }

  Scenario Outline: accepte la catégorie <category>
    Given path 'grocery-items'
    And request { category: '<category>', label: 'Article' }
    When method post
    Then status 201

    Examples:
      | category                   |
      | produce                    |
      | meat_seafood               |
      | bread_bakery               |
      | snacks                     |
      | frozen_foods               |
      | grains_rice_pasta          |
      | drinks                     |
      | sauces_dressing_condiments |
      | misc                       |

  Scenario: ajoute les nouveaux articles en fin de liste
    * def firstItem = call read('classpath:karate/common/create-grocery-item.feature') { groceryLabel: 'Premier' }
    * def secondItem = call read('classpath:karate/common/create-grocery-item.feature') { groceryLabel: 'Second' }

    Given path 'grocery-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.groceryItemId + "' || @.id=='" + secondItem.groceryItemId + "')]")
    And match ownItems[*].label == ['Premier', 'Second']

  Scenario: accepte un libellé vide
    * def createdItem = call read('classpath:karate/common/create-grocery-item.feature') { groceryLabel: '' }

    Given path 'grocery-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.groceryItemId)', category: 'produce', label: '', done: false }

  Scenario: renomme et coche un article sans changer sa catégorie
    * def createdItem = call read('classpath:karate/common/create-grocery-item.feature') { groceryCategory: 'frozen_foods' }

    Given path 'grocery-items', createdItem.groceryItemId
    And request { label: 'Pizza', done: true }
    When method put
    Then status 204

    Given path 'grocery-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.groceryItemId)', category: 'frozen_foods', label: 'Pizza', done: true }

  Scenario: supprime un article
    * def createdItem = call read('classpath:karate/common/create-grocery-item.feature')

    Given path 'grocery-items', createdItem.groceryItemId
    When method delete
    Then status 204

    Given path 'grocery-items'
    When method get
    Then status 200
    And match response[*].id !contains createdItem.groceryItemId

  Scenario: refuse un libellé de plus de 200 caractères
    * def tooLongLabel = 'x'.repeat(201)

    Given path 'grocery-items'
    And request { category: 'produce', label: '#(tooLongLabel)' }
    When method post
    Then status 400
    And match response.detail == 'Label must not exceed 200 characters'

  Scenario: refuse une catégorie inconnue
    Given path 'grocery-items'
    And request { category: 'pets', label: 'Croquettes' }
    When method post
    Then status 400
    And match response.detail == 'Unknown grocery category: pets'

  Scenario: refuse une requête sans catégorie, sans libellé ou sans état coché
    Given path 'grocery-items'
    And request { label: 'Tomates' }
    When method post
    Then status 400

    Given path 'grocery-items'
    And request { category: 'produce' }
    When method post
    Then status 400

    * def createdItem = call read('classpath:karate/common/create-grocery-item.feature')
    Given path 'grocery-items', createdItem.groceryItemId
    And request { label: 'Tomates' }
    When method put
    Then status 400

  Scenario: renvoie 404 pour un article inconnu
    Given path 'grocery-items', unknownId
    And request { label: 'Tomates', done: false }
    When method put
    Then status 404

    Given path 'grocery-items', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'grocery-items', 'pas-un-uuid'
    When method delete
    Then status 400
