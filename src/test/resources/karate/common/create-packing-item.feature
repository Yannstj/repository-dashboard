@ignore
Feature: Création d'un élément de la packing list, réutilisable par les autres scénarios

  Scenario:
    * def itemLabel = karate.get('itemLabel', 'Chargeur')
    * def itemNotes = karate.get('itemNotes', 'Prise type G')

    Given url baseUrl
    And path 'packing-items'
    And request { label: '#(itemLabel)', notes: '#(itemNotes)' }
    When method post
    Then status 201
    * def itemId = response.id
