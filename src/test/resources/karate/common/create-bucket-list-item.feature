@ignore
Feature: Création d'une envie de la bucket list, réutilisable par les autres scénarios

  Scenario:
    * def itemLabel = karate.get('itemLabel', 'Voir les aurores boréales')

    Given url baseUrl
    And path 'bucket-list-items'
    And request { label: '#(itemLabel)' }
    When method post
    Then status 201
    * def itemId = response.id
