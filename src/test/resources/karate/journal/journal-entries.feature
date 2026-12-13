@journal
Feature: Journal

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates a page then reads it back with its text and dates
    * def createdEntry = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: 'Dimanche', entryContent: 'Calme et lecture' }

    Given path 'journal-entries', createdEntry.entryId
    When method get
    Then status 200
    And match response == { id: '#(createdEntry.entryId)', title: 'Dimanche', content: 'Calme et lecture', createdAt: '#string', updatedAt: '#string' }
    And match response.updatedAt == response.createdAt

  Scenario: lists pages without their text, newest first
    * def olderEntry = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: 'Plus ancienne' }
    * def newerEntry = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: 'Plus récente' }

    Given path 'journal-entries'
    When method get
    Then status 200
    * def ownEntries = karate.jsonPath(response, "$[?(@.id=='" + olderEntry.entryId + "' || @.id=='" + newerEntry.entryId + "')]")
    And match ownEntries[*].title == ['Plus récente', 'Plus ancienne']
    And match each response == { id: '#string', title: '#string', createdAt: '#string', updatedAt: '#string' }

  Scenario: accepts a page with no title or text
    * def createdEntry = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: '', entryContent: '' }

    Given path 'journal-entries', createdEntry.entryId
    When method get
    Then status 200
    And match response contains { title: '', content: '' }

  Scenario: saves the title and text without changing the creation date
    * def createdEntry = call read('classpath:karate/common/create-journal-entry.feature')

    Given path 'journal-entries', createdEntry.entryId
    When method get
    Then status 200
    * def creationDate = response.createdAt

    Given path 'journal-entries', createdEntry.entryId
    And request { title: 'Titre modifié', content: 'Texte modifié' }
    When method put
    Then status 204

    Given path 'journal-entries', createdEntry.entryId
    When method get
    Then status 200
    And match response contains { title: 'Titre modifié', content: 'Texte modifié', createdAt: '#(creationDate)' }

  Scenario: deletes a page
    * def createdEntry = call read('classpath:karate/common/create-journal-entry.feature')

    Given path 'journal-entries', createdEntry.entryId
    When method delete
    Then status 204

    Given path 'journal-entries', createdEntry.entryId
    When method get
    Then status 404

    Given path 'journal-entries'
    When method get
    Then status 200
    And match response[*].id !contains createdEntry.entryId

  Scenario: rejects a title longer than 200 characters
    * def tooLongTitle = 'x'.repeat(201)

    Given path 'journal-entries'
    And request { title: '#(tooLongTitle)', content: '' }
    When method post
    Then status 400

  Scenario: rejects a text longer than 100,000 characters
    * def tooLongContent = 'x'.repeat(100001)

    Given path 'journal-entries'
    And request { title: 'Trop long', content: '#(tooLongContent)' }
    When method post
    Then status 400

  Scenario: rejects a request without title or text
    Given path 'journal-entries'
    And request { content: 'Sans titre' }
    When method post
    Then status 400

    Given path 'journal-entries'
    And request { title: 'Sans texte' }
    When method post
    Then status 400

  Scenario: returns 404 for an unknown page
    Given path 'journal-entries', unknownId
    When method get
    Then status 404

    Given path 'journal-entries', unknownId
    And request { title: 'Fantôme', content: '' }
    When method put
    Then status 404

    Given path 'journal-entries', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'journal-entries', 'pas-un-uuid'
    When method get
    Then status 400
