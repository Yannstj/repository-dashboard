@bucket-list-items
Feature: Bucket list

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée une envie non cochée puis la retrouve dans la liste
    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Voir les aurores boréales' }

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Voir les aurores boréales', done: false }

  Scenario: ajoute les nouvelles envies en fin de liste
    * def firstItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Première' }
    * def secondItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Seconde' }

    Given path 'bucket-list-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.itemId + "' || @.id=='" + secondItem.itemId + "')]")
    And match ownItems[*].label == ['Première', 'Seconde']

  Scenario: accepte une envie au libellé vide
    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: '' }

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: '', done: false }

  Scenario: modifie le libellé et coche l'envie
    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature')

    Given path 'bucket-list-items', createdItem.itemId
    And request { label: 'Voir la Patagonie', done: true }
    When method put
    Then status 204

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Voir la Patagonie', done: true }

  Scenario: garde la place de l'envie après modification
    * def firstItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Première' }
    * def secondItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Seconde' }

    Given path 'bucket-list-items', firstItem.itemId
    And request { label: 'Première modifiée', done: true }
    When method put
    Then status 204

    Given path 'bucket-list-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.itemId + "' || @.id=='" + secondItem.itemId + "')]")
    And match ownItems[*].label == ['Première modifiée', 'Seconde']

  Scenario: supprime une envie
    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature')

    Given path 'bucket-list-items', createdItem.itemId
    When method delete
    Then status 204

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response[*].id !contains createdItem.itemId

  Scenario: refuse un libellé de plus de 200 caractères
    * def tooLongLabel = 'x'.repeat(201)

    Given path 'bucket-list-items'
    And request { label: '#(tooLongLabel)' }
    When method post
    Then status 400

  Scenario: refuse une requête sans libellé ou sans état coché
    Given path 'bucket-list-items'
    And request {}
    When method post
    Then status 400

    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature')
    Given path 'bucket-list-items', createdItem.itemId
    And request { label: 'Sans état' }
    When method put
    Then status 400

  Scenario: renvoie 404 pour une envie inconnue
    Given path 'bucket-list-items', unknownId
    And request { label: 'Fantôme', done: false }
    When method put
    Then status 404

    Given path 'bucket-list-items', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'bucket-list-items', 'pas-un-uuid'
    When method delete
    Then status 400
