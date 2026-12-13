@planner
Feature: Planner tasks

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def weekStart = uniqueMonday()

  Scenario: creates an unchecked task then finds it in its week
    * def createdTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'tuesday', taskLabel: 'Réveil 9h max' }

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks == [{ id: '#(createdTask.taskId)', day: 'tuesday', label: 'Réveil 9h max', done: false }]
    And match response.highlights == []

  Scenario: returns two empty lists for a week without content
    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response == { tasks: [], highlights: [] }

  Scenario: orders tasks by day then by insertion order
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'weekend', taskLabel: 'Ménage' }
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'monday', taskLabel: 'Salle' }
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'friday', taskLabel: 'Cours' }
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'monday', taskLabel: 'Lire' }

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks[*].label == ['Salle', 'Lire', 'Cours', 'Ménage']

  Scenario: does not mix weeks
    * def otherWeek = uniqueMonday()
    * def thisWeekTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskLabel: 'Cette semaine' }
    * def otherWeekTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(otherWeek)', taskLabel: 'Autre semaine' }

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks[*].label == ['Cette semaine']

  Scenario: updates the label and checks the task without changing its day
    * def createdTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskDay: 'friday' }

    Given path 'planner', 'tasks', createdTask.taskId
    And request { label: 'Lire 30 min', done: true }
    When method put
    Then status 204

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks == [{ id: '#(createdTask.taskId)', day: 'friday', label: 'Lire 30 min', done: true }]

  Scenario: deletes a task
    * def createdTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)' }

    Given path 'planner', 'tasks', createdTask.taskId
    When method delete
    Then status 204

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks == []

  Scenario: accepts a task with an empty label
    Given path 'planner', 'tasks'
    And request { weekStart: '#(weekStart)', day: 'monday', label: '' }
    When method post
    Then status 201

  Scenario: rejects a week that does not start on a Monday
    * def notMonday = java.time.LocalDate.parse(weekStart).plusDays(1).toString()

    Given path 'planner', 'weeks', notMonday
    When method get
    Then status 400
    And match response.detail == 'Week start must be a Monday: ' + notMonday

    Given path 'planner', 'tasks'
    And request { weekStart: '#(notMonday)', day: 'monday', label: 'Lire' }
    When method post
    Then status 400

  Scenario: rejects an unknown day
    Given path 'planner', 'tasks'
    And request { weekStart: '#(weekStart)', day: 'sunday', label: 'Lire' }
    When method post
    Then status 400
    And match response.detail == 'Unknown planner day: sunday'

  Scenario: rejects a label longer than 200 characters
    * def tooLongLabel = 'x'.repeat(201)

    Given path 'planner', 'tasks'
    And request { weekStart: '#(weekStart)', day: 'monday', label: '#(tooLongLabel)' }
    When method post
    Then status 400

  Scenario: rejects an incomplete request
    Given path 'planner', 'tasks'
    And request { day: 'monday', label: 'Lire' }
    When method post
    Then status 400

    * def createdTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)' }
    Given path 'planner', 'tasks', createdTask.taskId
    And request { label: 'Sans état' }
    When method put
    Then status 400

  Scenario: rejects a malformed week date
    Given path 'planner', 'weeks', 'demain'
    When method get
    Then status 400

  Scenario: returns 404 for an unknown task
    Given path 'planner', 'tasks', unknownId
    And request { label: 'Fantôme', done: false }
    When method put
    Then status 404

    Given path 'planner', 'tasks', unknownId
    When method delete
    Then status 404
