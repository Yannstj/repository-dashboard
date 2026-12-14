@security
Feature: Note to self, workout routine and check-ins are per user

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: each user has their own note to self
    Given path 'note-to-self'
    And request { content: 'Note d Alice' }
    When method put
    Then status 204

    * configure headers = bob
    Given path 'note-to-self'
    And request { content: 'Note de Bob' }
    When method put
    Then status 204

    Given path 'note-to-self'
    When method get
    Then status 200
    And match response == { content: 'Note de Bob' }

    * configure headers = alice
    Given path 'note-to-self'
    When method get
    Then status 200
    And match response == { content: 'Note d Alice' }

  Scenario: each user has their own workout routine
    Given path 'workout-routine', 'friday'
    And request { emoji: '🧘', text: 'Yoga d Alice' }
    When method put
    Then status 204

    * configure headers = bob
    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[4] == { day: 'friday', emoji: '', text: '' }

    Given path 'workout-routine', 'friday'
    And request { emoji: '🏊', text: 'Natation de Bob' }
    When method put
    Then status 204

    * configure headers = alice
    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[4] == { day: 'friday', emoji: '🧘', text: 'Yoga d Alice' }

  Scenario: each user has their own check-in for the same day
    * def checkInDate = uniqueYear() + '-04-20'
    * def emptyCheckIn = { gratitude: '', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }

    Given path 'check-ins', checkInDate
    And request { gratitude: 'Merci d Alice', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    When method put
    Then status 204

    * configure headers = bob
    Given path 'check-ins', checkInDate
    When method get
    Then status 200
    And match response == emptyCheckIn

    Given path 'check-ins', checkInDate
    And request { gratitude: 'Merci de Bob', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    When method put
    Then status 204

    * configure headers = alice
    Given path 'check-ins', checkInDate
    When method get
    Then status 200
    And match response.gratitude == 'Merci d Alice'
