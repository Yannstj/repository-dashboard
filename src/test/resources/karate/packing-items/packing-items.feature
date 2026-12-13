@packing-items
Feature: Packing list

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates an unchecked item then finds it in the list
    * def createdItem = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Chargeur', itemNotes: 'Prise type G' }

    Given path 'packing-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Chargeur', notes: 'Prise type G', done: false }

  Scenario: appends new items at the end of the list
    * def firstItem = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Premier' }
    * def secondItem = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Second' }

    Given path 'packing-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.itemId + "' || @.id=='" + secondItem.itemId + "')]")
    And match ownItems[*].label == ['Premier', 'Second']

  Scenario: accepts an item with an empty label and no notes
    Given path 'packing-items'
    And request { label: '' }
    When method post
    Then status 201
    * def createdItemId = response.id

    Given path 'packing-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItemId)', label: '', notes: '', done: false }

  Scenario: updates the label and notes and checks the item
    * def createdItem = call read('classpath:karate/common/create-packing-item.feature')

    Given path 'packing-items', createdItem.itemId
    And request { label: 'Adaptateur', notes: 'Deux exemplaires', done: true }
    When method put
    Then status 204

    Given path 'packing-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Adaptateur', notes: 'Deux exemplaires', done: true }

  Scenario: clears the notes when they are absent from the update
    * def createdItem = call read('classpath:karate/common/create-packing-item.feature')

    Given path 'packing-items', createdItem.itemId
    And request { label: 'Chargeur', done: false }
    When method put
    Then status 204

    Given path 'packing-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Chargeur', notes: '', done: false }

  Scenario: keeps the item position after an update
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

  Scenario: deletes an item
    * def createdItem = call read('classpath:karate/common/create-packing-item.feature')

    Given path 'packing-items', createdItem.itemId
    When method delete
    Then status 204

    Given path 'packing-items'
    When method get
    Then status 200
    And match response[*].id !contains createdItem.itemId

  Scenario: rejects a label longer than 200 characters or notes longer than 500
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

  Scenario: rejects a request without label or checked state
    Given path 'packing-items'
    And request {}
    When method post
    Then status 400

    * def createdItem = call read('classpath:karate/common/create-packing-item.feature')
    Given path 'packing-items', createdItem.itemId
    And request { label: 'Sans état' }
    When method put
    Then status 400

  Scenario: returns 404 for an unknown item
    Given path 'packing-items', unknownId
    And request { label: 'Fantôme', done: false }
    When method put
    Then status 404

    Given path 'packing-items', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'packing-items', 'pas-un-uuid'
    When method delete
    Then status 400
