@entries
Feature: Entrées d'un mois

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def entryYear = uniqueYear()

  Scenario: renvoie uniquement les jours du mois demandé, triés par date, bords inclus
    * def createdHabit = call read('classpath:karate/common/create-habit.feature')
    * def habitId = createdHabit.habitId
    * def followingYear = entryYear + 1
    # Piège Karate : dans un littéral [...] une expression n'est évaluée que via '#(...)'
    * def entryDates = ['#(entryYear + "-12-31")', '#(entryYear + "-12-01")', '#(entryYear + "-11-30")', '#(followingYear + "-01-01")']
    # call sur un tableau : la feature appelée est exécutée une fois par élément
    * def entriesToTick = karate.map(entryDates, function(entryDate) { return { habitId: habitId, entryDate: entryDate } })
    * call read('classpath:karate/common/tick-entry.feature') entriesToTick

    Given path 'habits', 'entries'
    And param month = entryYear + '-12'
    When method get
    Then status 200
    And match response[*].date == ['#(entryYear + "-12-01")', '#(entryYear + "-12-31")']

  Scenario: renvoie une liste vide pour un mois sans données
    Given path 'habits', 'entries'
    And param month = entryYear + '-06'
    When method get
    Then status 200
    And match response == []

  Scenario Outline: refuse un mois invalide : <invalidMonth>
    Given path 'habits', 'entries'
    And param month = '<invalidMonth>'
    When method get
    Then status 400

    Examples:
      | invalidMonth |
      | decembre     |
      | 2026-13      |
      | 2026-1       |

  Scenario: refuse l'absence du paramètre mois
    Given path 'habits', 'entries'
    When method get
    Then status 400
