@note-to-self
Feature: Note to self

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: saves the note then reads it back
    Given path 'note-to-self'
    And request { content: 'Parce que je le vaux bien' }
    When method put
    Then status 204

    Given path 'note-to-self'
    When method get
    Then status 200
    And match response == { content: 'Parce que je le vaux bien' }

  Scenario: a new write replaces the previous note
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

  Scenario: accepts an empty note
    Given path 'note-to-self'
    And request { content: '' }
    When method put
    Then status 204

    Given path 'note-to-self'
    When method get
    Then status 200
    And match response == { content: '' }

  Scenario: accepts a 10,000-character note
    * def longestContent = 'x'.repeat(10000)
    Given path 'note-to-self'
    And request { content: '#(longestContent)' }
    When method put
    Then status 204

  Scenario: rejects a note longer than 10,000 characters
    * def tooLongContent = 'x'.repeat(10001)
    Given path 'note-to-self'
    And request { content: '#(tooLongContent)' }
    When method put
    Then status 400
    And match response.detail == 'Content must not exceed 10000 characters'

  Scenario: rejects a note without text
    Given path 'note-to-self'
    And request {}
    When method put
    Then status 400
