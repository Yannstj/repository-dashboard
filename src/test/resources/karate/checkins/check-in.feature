@checkins
Feature: Check-in quotidien

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def checkInDate = uniqueYear() + '-03-15'
    * def emptyCheckIn = { gratitude: '', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    * def filledCheckIn = { gratitude: 'Un bon café', affirmation: "J'ai le temps", breakfast: 'Porridge', lunch: 'Salade', dinner: 'Pâtes', snacks: 'Fruits' }

  Scenario: renvoie un check-in vide pour un jour sans saisie
    Given path 'check-ins', checkInDate
    When method get
    Then status 200
    And match response == emptyCheckIn

  Scenario: enregistre un check-in puis le relit
    Given path 'check-ins', checkInDate
    And request filledCheckIn
    When method put
    Then status 204

    Given path 'check-ins', checkInDate
    When method get
    Then status 200
    And match response == filledCheckIn

  Scenario: remplace le check-in précédent du même jour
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

  Scenario: garde les jours indépendants les uns des autres
    * def otherDate = uniqueYear() + '-09-30'

    Given path 'check-ins', checkInDate
    And request filledCheckIn
    When method put
    Then status 204

    Given path 'check-ins', otherDate
    When method get
    Then status 200
    And match response == emptyCheckIn

  Scenario: accepte un check-in entièrement vide
    Given path 'check-ins', checkInDate
    And request emptyCheckIn
    When method put
    Then status 204

  Scenario: accepte un texte de 2000 caractères
    * def maximumLengthText = new Array(2001).join('a')

    Given path 'check-ins', checkInDate
    And request { gratitude: '#(maximumLengthText)', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    When method put
    Then status 204

  Scenario: refuse un texte de 2001 caractères
    * def tooLongText = new Array(2002).join('a')

    Given path 'check-ins', checkInDate
    And request { gratitude: '#(tooLongText)', affirmation: '', breakfast: '', lunch: '', dinner: '', snacks: '' }
    When method put
    Then status 400
    And match response.detail == 'Gratitude must not exceed 2000 characters'

  Scenario: refuse une requête à laquelle il manque un champ
    Given path 'check-ins', checkInDate
    And request { gratitude: 'Un bon café', affirmation: '', breakfast: '', lunch: '', dinner: '' }
    When method put
    Then status 400

  Scenario Outline: refuse une date invalide : <invalidDate>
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
