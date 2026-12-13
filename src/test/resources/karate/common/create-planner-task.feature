@ignore
Feature: Création d'une tâche du Planner, réutilisable par les autres scénarios

  Scenario:
    * def weekStart = karate.get('weekStart', uniqueMonday())
    * def taskDay = karate.get('taskDay', 'monday')
    * def taskLabel = karate.get('taskLabel', 'Lire 20 min')

    Given url baseUrl
    And path 'planner', 'tasks'
    And request { weekStart: '#(weekStart)', day: '#(taskDay)', label: '#(taskLabel)' }
    When method post
    Then status 201
    * def taskId = response.id
