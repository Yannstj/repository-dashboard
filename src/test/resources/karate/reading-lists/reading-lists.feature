@reading-lists
Feature: Reading lists

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates a row then finds it in the list
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingList: 'up_next', readingEmoji: '🐉', readingText: 'Fourth Wing' }

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.readingItemId)', list: 'up_next', emoji: '🐉', text: 'Fourth Wing' }

  Scenario: appends new rows at the end of the list
    * def firstItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingText: 'Première' }
    * def secondItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingText: 'Seconde' }

    Given path 'reading-list-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.readingItemId + "' || @.id=='" + secondItem.readingItemId + "')]")
    And match ownItems[*].text == ['Première', 'Seconde']

  Scenario: accepts an empty text
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingText: '' }

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.readingItemId)', list: 'current', emoji: '📖', text: '' }

  Scenario: trims the emoji
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingEmoji: '  📖 ', readingText: '' }

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.readingItemId)', list: 'current', emoji: '📖', text: '' }

  Scenario: updates the emoji and text without changing the list
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingList: 'up_next' }

    Given path 'reading-list-items', createdItem.readingItemId
    And request { emoji: '🕯️', text: 'Autre livre' }
    When method put
    Then status 204

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.readingItemId)', list: 'up_next', emoji: '🕯️', text: 'Autre livre' }

  Scenario: deletes a row
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature')

    Given path 'reading-list-items', createdItem.readingItemId
    When method delete
    Then status 204

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response[*].id !contains createdItem.readingItemId

  Scenario: rejects an empty or too long emoji
    * def tooLongEmoji = 'x'.repeat(17)

    Given path 'reading-list-items'
    And request { list: 'current', emoji: '', text: 'Livre' }
    When method post
    Then status 400

    Given path 'reading-list-items'
    And request { list: 'current', emoji: '#(tooLongEmoji)', text: 'Livre' }
    When method post
    Then status 400

  Scenario: rejects a text longer than 200 characters
    * def tooLongText = 'x'.repeat(201)

    Given path 'reading-list-items'
    And request { list: 'current', emoji: '📖', text: '#(tooLongText)' }
    When method post
    Then status 400

  Scenario: rejects an unknown list
    Given path 'reading-list-items'
    And request { list: 'finished', emoji: '📖', text: 'Livre' }
    When method post
    Then status 400
    And match response.detail == 'Unknown reading list: finished'

  Scenario: rejects a request without list, emoji or text
    Given path 'reading-list-items'
    And request { emoji: '📖', text: 'Livre' }
    When method post
    Then status 400

    Given path 'reading-list-items'
    And request { list: 'current', text: 'Livre' }
    When method post
    Then status 400

    Given path 'reading-list-items'
    And request { list: 'current', emoji: '📖' }
    When method post
    Then status 400

  Scenario: returns 404 for an unknown row
    Given path 'reading-list-items', unknownId
    And request { emoji: '📖', text: 'Livre' }
    When method put
    Then status 404

    Given path 'reading-list-items', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'reading-list-items', 'pas-un-uuid'
    When method delete
    Then status 400
