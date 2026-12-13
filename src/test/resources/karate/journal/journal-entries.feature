@journal
Feature: Journal

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée une page puis la relit avec son texte et ses dates
    * def createdEntry = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: 'Dimanche', entryContent: 'Calme et lecture' }

    Given path 'journal-entries', createdEntry.entryId
    When method get
    Then status 200
    And match response == { id: '#(createdEntry.entryId)', title: 'Dimanche', content: 'Calme et lecture', createdAt: '#string', updatedAt: '#string' }
    And match response.updatedAt == response.createdAt

  Scenario: liste les pages sans leur texte, la plus récente d'abord
    * def olderEntry = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: 'Plus ancienne' }
    * def newerEntry = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: 'Plus récente' }

    Given path 'journal-entries'
    When method get
    Then status 200
    * def ownEntries = karate.jsonPath(response, "$[?(@.id=='" + olderEntry.entryId + "' || @.id=='" + newerEntry.entryId + "')]")
    And match ownEntries[*].title == ['Plus récente', 'Plus ancienne']
    And match each response == { id: '#string', title: '#string', createdAt: '#string', updatedAt: '#string' }

  Scenario: accepte une page sans titre ni texte
    * def createdEntry = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: '', entryContent: '' }

    Given path 'journal-entries', createdEntry.entryId
    When method get
    Then status 200
    And match response contains { title: '', content: '' }

  Scenario: enregistre le titre et le texte sans changer la date de création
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

  Scenario: supprime une page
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

  Scenario: refuse un titre de plus de 200 caractères
    * def tooLongTitle = 'x'.repeat(201)

    Given path 'journal-entries'
    And request { title: '#(tooLongTitle)', content: '' }
    When method post
    Then status 400

  Scenario: refuse un texte de plus de 100 000 caractères
    * def tooLongContent = 'x'.repeat(100001)

    Given path 'journal-entries'
    And request { title: 'Trop long', content: '#(tooLongContent)' }
    When method post
    Then status 400

  Scenario: refuse une requête sans titre ou sans texte
    Given path 'journal-entries'
    And request { content: 'Sans titre' }
    When method post
    Then status 400

    Given path 'journal-entries'
    And request { title: 'Sans texte' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour une page inconnue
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

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'journal-entries', 'pas-un-uuid'
    When method get
    Then status 400
