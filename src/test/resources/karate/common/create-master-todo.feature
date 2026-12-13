@ignore
Feature: Creates a Master To Do List task, reusable by other scenarios

  Scenario:
    * def todoLabel = karate.get('todoLabel', 'Appeler la banque')

    Given url baseUrl
    And path 'master-todos'
    And request { label: '#(todoLabel)' }
    When method post
    Then status 201
    * def todoId = response.id
