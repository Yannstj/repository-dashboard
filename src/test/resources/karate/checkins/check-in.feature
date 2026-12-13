@checkins
Feature: Daily check-in

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def checkInDate = uniqueYear() + '-03-15'
    * def emptyCheckIn = { gratitude: '', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    * def filledCheckIn = { gratitude: 'Un bon café', affirmation: "J'ai le temps", breakfast: 'Porridge', lunch: 'Salade', dinner: 'Pâtes', snacks: 'Fruits' }

  Scenario: returns an empty check-in for a day without input
    Given path 'check-ins', checkInDate
    When method get
    Then status 200
    And match response == emptyCheckIn

  Scenario: saves a check-in then reads it back
    Given path 'check-ins', checkInDate
    And request filledCheckIn
    When method put
    Then status 204

    Given path 'check-ins', checkInDate
    When method get
    Then status 200
    And match response == filledCheckIn

  Scenario: replaces the previous check-in of the same day
    Given path 'check-ins', checkInDate
    And request filledCheckIn
    When method put
    Then status 204

    Given path 'check-ins', checkInDate
    And request { gratitude: 'Mise à jour', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    When method put
    Then status 204

    Given path 'check-ins', checkInDate
    When method get
    Then status 200
    And match response == { gratitude: 'Mise à jour', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }

  Scenario: keeps days independent from each other
    * def otherDate = uniqueYear() + '-09-30'

    Given path 'check-ins', checkInDate
    And request filledCheckIn
    When method put
    Then status 204

    Given path 'check-ins', otherDate
    When method get
    Then status 200
    And match response == emptyCheckIn

  Scenario: accepts a completely empty check-in
    Given path 'check-ins', checkInDate
    And request emptyCheckIn
    When method put
    Then status 204

  Scenario: accepts a 2000-character text
    * def maximumLengthText = new Array(2001).join('a')

    Given path 'check-ins', checkInDate
    And request { gratitude: '#(maximumLengthText)', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    When method put
    Then status 204

  Scenario: rejects a 2001-character text
    * def tooLongText = new Array(2002).join('a')

    Given path 'check-ins', checkInDate
    And request { gratitude: '#(tooLongText)', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    When method put
    Then status 400
    And match response.detail == 'Gratitude must not exceed 2000 characters'

  Scenario: rejects a request with a missing field
    Given path 'check-ins', checkInDate
    And request { gratitude: 'Un bon café', affirmation: '', breakfast: '', lunch: '', dinner: '' }
    When method put
    Then status 400

  Scenario Outline: rejects an invalid date: <invalidDate>
    Given path 'check-ins', '<invalidDate>'
    When method get
    Then status 400

    Given path 'check-ins', '<invalidDate>'
    And request emptyCheckIn
    When method put
    Then status 400

    Examples:
      | invalidDate |
      | pas-une-date |
      | 2026-13-45  |
