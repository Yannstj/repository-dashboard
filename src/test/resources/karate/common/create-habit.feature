@ignore
Feature: Creates a habit, reusable by other scenarios

  Scenario:
    * def habitName = karate.get('habitName', 'Habitude')
    * def habitPosition = karate.get('habitPosition', uniquePosition())
    * def habitCategory = karate.get('habitCategory', 'tracker')

    Given url baseUrl
    And path 'habits'
    And request { name: '#(habitName)', position: '#(habitPosition)', category: '#(habitCategory)' }
    When method post
    Then status 201
    * def habitId = response.id
