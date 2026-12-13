@ignore
Feature: Création d'une page du journal, réutilisable par les autres scénarios

  Scenario:
    * def entryTitle = karate.get('entryTitle', 'Une bonne journée')
    * def entryContent = karate.get('entryContent', 'Beaucoup de choses à raconter')

    Given url baseUrl
    And path 'journal-entries'
    And request { title: '#(entryTitle)', content: '#(entryContent)' }
    When method post
    Then status 201
    * def entryId = response.id
