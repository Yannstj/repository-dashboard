@packing-items
Feature: Packing list

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée un élément non coché puis le retrouve dans la liste
    * def createdItem = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Chargeur', itemNotes: 'Prise type G' }

    Given path 'packing-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Chargeur', notes: 'Prise type G', done: false }

  Scenario: ajoute les nouveaux éléments en fin de liste
    * def firstItem = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Premier' }
    * def secondItem = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Second' }

    Given path 'packing-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.itemId + "' || @.id=='" + secondItem.itemId + "')]")
    And match ownItems[*].label == ['Premier', 'Second']

  Scenario: accepte un élément au libellé vide et sans notes
    Given path 'packing-items'
    And request { label: '' }
    When method post
    Then status 201
    * def createdItemId = response.id

    Given path 'packing-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItemId)', label: '', notes: '', done: false }

  Scenario: modifie le libellé, les notes et coche l'élément
    * def createdItem = call read('classpath:karate/common/create-packing-item.feature')

    Given path 'packing-items', createdItem.itemId
    And request { label: 'Adaptateur', notes: 'Deux exemplaires', done: true }
    When method put
    Then status 204

    Given path 'packing-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Adaptateur', notes: 'Deux exemplaires', done: true }

  Scenario: vide les notes quand elles sont absentes à la modification
    * def createdItem = call read('classpath:karate/common/create-packing-item.feature')

    Given path 'packing-items', createdItem.itemId
    And request { label: 'Chargeur', done: false }
    When method put
    Then status 204

    Given path 'packing-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Chargeur', notes: '', done: false }

  Scenario: garde la place de l'élément après modification
    * def firstItem = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Premier' }
    * def secondItem = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Second' }

    Given path 'packing-items', firstItem.itemId
    And request { label: 'Premier modifié', notes: '', done: true }
    When method put
    Then status 204

    Given path 'packing-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.itemId + "' || @.id=='" + secondItem.itemId + "')]")
    And match ownItems[*].label == ['Premier modifié', 'Second']

  Scenario: supprime un élément
    * def createdItem = call read('classpath:karate/common/create-packing-item.feature')

    Given path 'packing-items', createdItem.itemId
    When method delete
    Then status 204

    Given path 'packing-items'
    When method get
    Then status 200
    And match response[*].id !contains createdItem.itemId

  Scenario: refuse un libellé de plus de 200 caractères ou des notes de plus de 500
    * def tooLongLabel = 'x'.repeat(201)
    * def tooLongNotes = 'x'.repeat(501)

    Given path 'packing-items'
    And request { label: '#(tooLongLabel)' }
    When method post
    Then status 400

    Given path 'packing-items'
    And request { label: 'Chargeur', notes: '#(tooLongNotes)' }
    When method post
    Then status 400

  Scenario: refuse une requête sans libellé ou sans état coché
    Given path 'packing-items'
    And request {}
    When method post
    Then status 400

    * def createdItem = call read('classpath:karate/common/create-packing-item.feature')
    Given path 'packing-items', createdItem.itemId
    And request { label: 'Sans état' }
    When method put
    Then status 400

  Scenario: renvoie 404 pour un élément inconnu
    Given path 'packing-items', unknownId
    And request { label: 'Fantôme', done: false }
    When method put
    Then status 404

    Given path 'packing-items', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'packing-items', 'pas-un-uuid'
    When method delete
    Then status 400
