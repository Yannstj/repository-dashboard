@workout-routine
Feature: Programme d'entraînement de la semaine

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: renvoie toujours les sept jours du lundi au dimanche
    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[*].day == ['monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday', 'sunday']

  Scenario: enregistre le programme d'un jour puis le relit
    Given path 'workout-routine', 'tuesday'
    And request { emoji: '🏃', text: 'Course 5 km' }
    When method put
    Then status 204

    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[1] == { day: 'tuesday', emoji: '🏃', text: 'Course 5 km' }

  Scenario: une nouvelle écriture remplace le programme du jour sans toucher aux autres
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

  Scenario: accepte un jour vide
    Given path 'workout-routine', 'sunday'
    And request { emoji: '', text: '' }
    When method put
    Then status 204

    Given path 'workout-routine'
    When method get
    Then status 200
    And match response[6] == { day: 'sunday', emoji: '', text: '' }

  Scenario: refuse un emoji de plus de 16 caractères
    * def tooLongEmoji = 'x'.repeat(17)
    Given path 'workout-routine', 'monday'
    And request { emoji: '#(tooLongEmoji)', text: 'Pompes' }
    When method put
    Then status 400
    And match response.detail == 'Emoji must not exceed 16 characters'

  Scenario: refuse un texte de plus de 200 caractères
    * def tooLongText = 'x'.repeat(201)
    Given path 'workout-routine', 'monday'
    And request { emoji: '💪', text: '#(tooLongText)' }
    When method put
    Then status 400
    And match response.detail == 'Text must not exceed 200 characters'

  Scenario: refuse un jour inconnu
    Given path 'workout-routine', 'funday'
    And request { emoji: '💪', text: 'Pompes' }
    When method put
    Then status 400
    And match response.detail == 'Unknown week day: funday'

  Scenario: refuse une requête sans emoji ou sans texte
    Given path 'workout-routine', 'monday'
    And request { text: 'Pompes' }
    When method put
    Then status 400

    Given path 'workout-routine', 'monday'
    And request { emoji: '💪' }
    When method put
    Then status 400
