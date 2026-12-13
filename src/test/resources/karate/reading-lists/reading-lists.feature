@reading-lists
Feature: Listes de lecture

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée une ligne puis la retrouve dans la liste
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingList: 'up_next', readingEmoji: '🐉', readingText: 'Fourth Wing' }

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.readingItemId)', list: 'up_next', emoji: '🐉', text: 'Fourth Wing' }

  Scenario: ajoute les nouvelles lignes en fin de liste
    * def firstItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingText: 'Première' }
    * def secondItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingText: 'Seconde' }

    Given path 'reading-list-items'
    When method get
    Then status 200
    * def ownItems = karate.jsonPath(response, "$[?(@.id=='" + firstItem.readingItemId + "' || @.id=='" + secondItem.readingItemId + "')]")
    And match ownItems[*].text == ['Première', 'Seconde']

  Scenario: accepte un texte vide
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingText: '' }

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.readingItemId)', list: 'current', emoji: '📖', text: '' }

  Scenario: modifie l'emoji et le texte sans changer la liste
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature') { readingList: 'up_next' }

    Given path 'reading-list-items', createdItem.readingItemId
    And request { emoji: '🕯️', text: 'Autre livre' }
    When method put
    Then status 204

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response contains { id: '#(createdItem.readingItemId)', list: 'up_next', emoji: '🕯️', text: 'Autre livre' }

  Scenario: supprime une ligne
    * def createdItem = call read('classpath:karate/common/create-reading-list-item.feature')

    Given path 'reading-list-items', createdItem.readingItemId
    When method delete
    Then status 204

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response[*].id !contains createdItem.readingItemId

  Scenario: refuse un emoji vide ou trop long
    * def tooLongEmoji = 'x'.repeat(17)

    Given path 'reading-list-items'
    And request { list: 'current', emoji: '', text: 'Livre' }
    When method post
    Then status 400

    Given path 'reading-list-items'
    And request { list: 'current', emoji: '#(tooLongEmoji)', text: 'Livre' }
    When method post
    Then status 400

  Scenario: refuse un texte de plus de 200 caractères
    * def tooLongText = 'x'.repeat(201)

    Given path 'reading-list-items'
    And request { list: 'current', emoji: '📖', text: '#(tooLongText)' }
    When method post
    Then status 400

  Scenario: refuse une liste inconnue
    Given path 'reading-list-items'
    And request { list: 'finished', emoji: '📖', text: 'Livre' }
    When method post
    Then status 400
    And match response.detail == 'Unknown reading list: finished'

  Scenario: refuse une requête sans liste, sans emoji ou sans texte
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

  Scenario: renvoie 404 pour une ligne inconnue
    Given path 'reading-list-items', unknownId
    And request { emoji: '📖', text: 'Livre' }
    When method put
    Then status 404

    Given path 'reading-list-items', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'reading-list-items', 'pas-un-uuid'
    When method delete
    Then status 400
