@stats
Feature: Planner statistics

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def expectedWeeks = ['#(localMonday(7))', '#(localMonday(6))', '#(localMonday(5))', '#(localMonday(4))', '#(localMonday(3))', '#(localMonday(2))', '#(localMonday(1))', '#(localMonday(0))']

  Scenario: lists the last 8 weeks from the oldest to the current one
    Given path 'stats', 'planner'
    When method get
    Then status 200
    And match response.weeks == '#[8]'
    And match response.weeks[*].weekStart == expectedWeeks
    And match each response.weeks contains { total: '#number', done: '#number' }

  Scenario: counts the tasks and the checked tasks of the current week
    Given path 'stats', 'planner'
    When method get
    Then status 200
    * def before = response.weeks[7]

    * def firstTask = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(localMonday(0))' }
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(localMonday(0))', taskDay: 'weekend' }
    Given path 'planner', 'tasks', firstTask.taskId
    And request { label: 'Fait', done: true }
    When method put
    Then status 204

    Given path 'stats', 'planner'
    When method get
    Then status 200
    And match response.weeks[7] == { weekStart: '#(localMonday(0))', total: '#(before.total + 2)', done: '#(before.done + 1)' }

  Scenario: counts a task of the oldest week and ignores the week before
    Given path 'stats', 'planner'
    When method get
    Then status 200
    * def before = response.weeks[0]

    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(localMonday(7))' }
    * call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(localMonday(8))' }

    Given path 'stats', 'planner'
    When method get
    Then status 200
    And match response.weeks[0] == { weekStart: '#(localMonday(7))', total: '#(before.total + 1)', done: '#(before.done)' }
    And match response.weeks[*].weekStart == expectedWeeks
