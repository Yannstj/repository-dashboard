@workout-routine
Feature: Weekly workout routine

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: always returns the seven days from Monday to Sunday
    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[*].day == ['monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday', 'sunday']

  Scenario: saves the routine of a day then reads it back
    Given path 'workout-routine', 'tuesday'
    And request { emoji: '🏃', text: 'Course 5 km' }
    When method put
    Then status 204

    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[1] == { day: 'tuesday', emoji: '🏃', text: 'Course 5 km' }

  Scenario: a new write replaces the day's routine without touching the others
    Given path 'workout-routine', 'wednesday'
    And request { emoji: '🚴', text: 'Vélo' }
    When method put
    Then status 204

    Given path 'workout-routine', 'thursday'
    And request { emoji: '🏊', text: 'Natation' }
    When method put
    Then status 204

    Given path 'workout-routine', 'wednesday'
    And request { emoji: '🧘', text: 'Yoga' }
    When method put
    Then status 204

    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[2] == { day: 'wednesday', emoji: '🧘', text: 'Yoga' }
    And match response[3] == { day: 'thursday', emoji: '🏊', text: 'Natation' }

  Scenario: accepts an empty day
    Given path 'workout-routine', 'sunday'
    And request { emoji: '', text: '' }
    When method put
    Then status 204

    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[6] == { day: 'sunday', emoji: '', text: '' }

  Scenario: rejects an emoji longer than 16 characters
    * def tooLongEmoji = 'x'.repeat(17)
    Given path 'workout-routine', 'monday'
    And request { emoji: '#(tooLongEmoji)', text: 'Pompes' }
    When method put
    Then status 400
    And match response.detail == 'Emoji must not exceed 16 characters'

  Scenario: rejects a text longer than 200 characters
    * def tooLongText = 'x'.repeat(201)
    Given path 'workout-routine', 'monday'
    And request { emoji: '💪', text: '#(tooLongText)' }
    When method put
    Then status 400
    And match response.detail == 'Text must not exceed 200 characters'

  Scenario: rejects an unknown day
    Given path 'workout-routine', 'funday'
    And request { emoji: '💪', text: 'Pompes' }
    When method put
    Then status 400
    And match response.detail == 'Unknown week day: funday'

  Scenario: rejects a request without emoji or text
    Given path 'workout-routine', 'monday'
    And request { text: 'Pompes' }
    When method put
    Then status 400

    Given path 'workout-routine', 'monday'
    And request { emoji: '💪' }
    When method put
    Then status 400
