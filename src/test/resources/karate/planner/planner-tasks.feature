@planner
Feature: Tâches du Planner

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def weekStart = uniqueMonday()

  Scenario: crée une tâche non cochée puis la retrouve dans sa semaine
    * def createdTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'tuesday', taskLabel: 'Réveil 9h max' }

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks == [{ id: '#(createdTask.taskId)', day: 'tuesday', label: 'Réveil 9h max', done: false }]
    And match response.highlights == []

  Scenario: renvoie deux listes vides pour une semaine sans contenu
    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response == { tasks: [], highlights: [] }

  Scenario: classe les tâches par jour puis par ordre d'ajout
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'weekend', taskLabel: 'Ménage' }
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'monday', taskLabel: 'Salle' }
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'friday', taskLabel: 'Cours' }
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'monday', taskLabel: 'Lire' }

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks[*].label == ['Salle', 'Lire', 'Cours', 'Ménage']

  Scenario: ne mélange pas les semaines
    * def otherWeek = uniqueMonday()
    * def thisWeekTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskLabel: 'Cette semaine' }
    * def otherWeekTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(otherWeek)', taskLabel: 'Autre semaine' }

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks[*].label == ['Cette semaine']

  Scenario: modifie le libellé et coche la tâche sans la changer de jour
    * def createdTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'friday' }

    Given path 'planner', 'tasks', createdTask.taskId
    And request { label: 'Lire 30 min', done: true }
    When method put
    Then status 204

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks == [{ id: '#(createdTask.taskId)', day: 'friday', label: 'Lire 30 min', done: true }]

  Scenario: supprime une tâche
    * def createdTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)' }

    Given path 'planner', 'tasks', createdTask.taskId
    When method delete
    Then status 204

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks == []

  Scenario: accepte une tâche au libellé vide
    Given path 'planner', 'tasks'
    And request { weekStart: '#(weekStart)', day: 'monday', label: '' }
    When method post
    Then status 201

  Scenario: refuse une semaine qui ne commence pas un lundi
    * def notMonday = java.time.LocalDate.parse(weekStart).plusDays(1).toString()

    Given path 'planner', 'weeks', notMonday
    When method get
    Then status 400
    And match response.detail == 'Week start must be a Monday: ' + notMonday

    Given path 'planner', 'tasks'
    And request { weekStart: '#(notMonday)', day: 'monday', label: 'Lire' }
    When method post
    Then status 400

  Scenario: refuse un jour inconnu
    Given path 'planner', 'tasks'
    And request { weekStart: '#(weekStart)', day: 'sunday', label: 'Lire' }
    When method post
    Then status 400
    And match response.detail == 'Unknown planner day: sunday'

  Scenario: refuse un libellé de plus de 200 caractères
    * def tooLongLabel = 'x'.repeat(201)

    Given path 'planner', 'tasks'
    And request { weekStart: '#(weekStart)', day: 'monday', label: '#(tooLongLabel)' }
    When method post
    Then status 400

  Scenario: refuse une requête incomplète
    Given path 'planner', 'tasks'
    And request { day: 'monday', label: 'Lire' }
    When method post
    Then status 400

    * def createdTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)' }
    Given path 'planner', 'tasks', createdTask.taskId
    And request { label: 'Sans état' }
    When method put
    Then status 400

  Scenario: refuse une date de semaine mal formée
    Given path 'planner', 'weeks', 'demain'
    When method get
    Then status 400

  Scenario: renvoie 404 pour une tâche inconnue
    Given path 'planner', 'tasks', unknownId
    And request { label: 'Fantôme', done: false }
    When method put
    Then status 404

    Given path 'planner', 'tasks', unknownId
    When method delete
    Then status 404
