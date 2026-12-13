@bucket-list-items
Feature: Bucket list

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates an unchecked item then finds it in the list
    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Voir les aurores boréales' }

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Voir les aurores boréales', done: false }

  Scenario: appends new items at the end of the list
    * def firstItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Première' }
    * def secondItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Seconde' }

    Given path 'bucket-list-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.itemId + "' || @.id=='" + secondItem.itemId + "')]")
    And match ownItems[*].label == ['Première', 'Seconde']

  Scenario: accepts an item with an empty label
    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: '' }

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: '', done: false }

  Scenario: updates the label and checks the item
    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature')

    Given path 'bucket-list-items', createdItem.itemId
    And request { label: 'Voir la Patagonie', done: true }
    When method put
    Then status 204

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.itemId)', label: 'Voir la Patagonie', done: true }

  Scenario: keeps the item position after an update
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

  Scenario: deletes an item
    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature')

    Given path 'bucket-list-items', createdItem.itemId
    When method delete
    Then status 204

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response[*].id !contains createdItem.itemId

  Scenario: rejects a label longer than 200 characters
    * def tooLongLabel = 'x'.repeat(201)

    Given path 'bucket-list-items'
    And request { label: '#(tooLongLabel)' }
    When method post
    Then status 400

  Scenario: rejects a request without label or checked state
    Given path 'bucket-list-items'
    And request {}
    When method post
    Then status 400

    * def createdItem = call read('classpath:karate/common/create-bucket-list-item.feature')
    Given path 'bucket-list-items', createdItem.itemId
    And request { label: 'Sans état' }
    When method put
    Then status 400

  Scenario: returns 404 for an unknown item
    Given path 'bucket-list-items', unknownId
    And request { label: 'Fantôme', done: false }
    When method put
    Then status 404

    Given path 'bucket-list-items', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'bucket-list-items', 'pas-un-uuid'
    When method delete
    Then status 400
