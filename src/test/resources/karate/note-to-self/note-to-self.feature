@note-to-self
Feature: Note to self

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: enregistre la note puis la relit
    Given path 'note-to-self'
    And request { content: 'Parce que je le vaux bien' }
    When method put
    Then status 204

    Given path 'note-to-self'
    When method get
    Then status 200
    And match response == { content: 'Parce que je le vaux bien' }

  Scenario: une nouvelle écriture remplace la note précédente
    Given path 'note-to-self'
    And request { content: 'Première version' }
    When method put
    Then status 204

    Given path 'note-to-self'
    And request { content: 'Seconde version' }
    When method put
    Then status 204

    Given path 'note-to-self'
    When method get
    Then status 200
    And match response.content == 'Seconde version'

  Scenario: accepte une note vide
    Given path 'note-to-self'
    And request { content: '' }
    When method put
    Then status 204

    Given path 'note-to-self'
    When method get
    Then status 200
    And match response == { content: '' }

  Scenario: accepte une note de 10 000 caractères
    * def longestContent = 'x'.repeat(10000)
    Given path 'note-to-self'
    And request { content: '#(longestContent)' }
    When method put
    Then status 204

  Scenario: refuse une note de plus de 10 000 caractères
    * def tooLongContent = 'x'.repeat(10001)
    Given path 'note-to-self'
    And request { content: '#(tooLongContent)' }
    When method put
    Then status 400
    And match response.detail == 'Content must not exceed 10000 characters'

  Scenario: refuse une note sans texte
    Given path 'note-to-self'
    And request {}
    When method put
    Then status 400
