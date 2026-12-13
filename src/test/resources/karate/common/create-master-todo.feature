@ignore
Feature: Création d'une tâche de la Master To Do List, réutilisable par les autres scénarios

  Scenario:
    * def todoLabel = karate.get('todoLabel', 'Appeler la banque')

    Given url baseUrl
    And path 'master-todos'
    And request { label: '#(todoLabel)' }
    When method post
    Then status 201
    * def todoId = response.id
