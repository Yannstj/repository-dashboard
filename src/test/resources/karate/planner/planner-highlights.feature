@planner
Feature: Temps forts du Planner

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def weekStart = uniqueMonday()

  Scenario: crée un temps fort puis le retrouve dans sa semaine
    Given path 'planner', 'highlights'
    And request { weekStart: '#(weekStart)', day: 'monday', emoji: '🏋️', text: 'Aller à la salle' }
    When method post
    Then status 201
    * def highlightId = response.id

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.highlights == [{ id: '#(highlightId)', day: 'monday', emoji: '🏋️', text: 'Aller à la salle' }]
    And match response.tasks == []

  Scenario: classe les temps forts par jour puis par ordre d'ajout
    * def createHighlight = read('classpath:karate/common/create-planner-highlight.feature')
    * call createHighlight { weekStart: '#(weekStart)', highlightDay: 'thursday', highlightText: 'Jeudi' }
    * call createHighlight { weekStart: '#(weekStart)', highlightDay: 'monday', highlightText: 'Lundi 1' }
    * call createHighlight { weekStart: '#(weekStart)', highlightDay: 'monday', highlightText: 'Lundi 2' }

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.highlights[*].text == ['Lundi 1', 'Lundi 2', 'Jeudi']

  Scenario: modifie l'emoji et le texte sans changer de jour
    * def createdHighlight = call read('classpath:karate/common/create-planner-highlight.feature') { weekStart: '#(weekStart)', highlightDay: 'friday' }

    Given path 'planner', 'highlights', createdHighlight.highlightId
    And request { emoji: '🎬', text: 'Film en soirée' }
    When method put
    Then status 204

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.highlights == [{ id: '#(createdHighlight.highlightId)', day: 'friday', emoji: '🎬', text: 'Film en soirée' }]

  Scenario: supprime un temps fort
    * def createdHighlight = call read('classpath:karate/common/create-planner-highlight.feature') { weekStart: '#(weekStart)' }

    Given path 'planner', 'highlights', createdHighlight.highlightId
    When method delete
    Then status 204

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.highlights == []

  Scenario: accepte un texte vide
    Given path 'planner', 'highlights'
    And request { weekStart: '#(weekStart)', day: 'monday', emoji: '✨', text: '' }
    When method post
    Then status 201

  Scenario: refuse un emoji vide ou trop long
    Given path 'planner', 'highlights'
    And request { weekStart: '#(weekStart)', day: 'monday', emoji: '', text: 'Salle' }
    When method post
    Then status 400

    * def tooLongEmoji = 'x'.repeat(17)
    Given path 'planner', 'highlights'
    And request { weekStart: '#(weekStart)', day: 'monday', emoji: '#(tooLongEmoji)', text: 'Salle' }
    When method post
    Then status 400

  Scenario: refuse un texte de plus de 500 caractères
    * def tooLongText = 'x'.repeat(501)

    Given path 'planner', 'highlights'
    And request { weekStart: '#(weekStart)', day: 'monday', emoji: '✨', text: '#(tooLongText)' }
    When method post
    Then status 400

  Scenario: refuse une semaine qui ne commence pas un lundi ou un jour inconnu
    * def notMonday = java.time.LocalDate.parse(weekStart).plusDays(2).toString()

    Given path 'planner', 'highlights'
    And request { weekStart: '#(notMonday)', day: 'monday', emoji: '✨', text: 'Salle' }
    When method post
    Then status 400

    Given path 'planner', 'highlights'
    And request { weekStart: '#(weekStart)', day: 'sunday', emoji: '✨', text: 'Salle' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour un temps fort inconnu
    Given path 'planner', 'highlights', unknownId
    And request { emoji: '✨', text: 'Fantôme' }
    When method put
    Then status 404

    Given path 'planner', 'highlights', unknownId
    When method delete
    Then status 404
