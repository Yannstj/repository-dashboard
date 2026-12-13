@ignore
Feature: Creates a packing list item, reusable by other scenarios

  Scenario:
    * def itemLabel = karate.get('itemLabel', 'Chargeur')
    * def itemNotes = karate.get('itemNotes', 'Prise type G')

    Given url baseUrl
    And path 'packing-items'
    And request { label: '#(itemLabel)', notes: '#(itemNotes)' }
    When method post
    Then status 201
    * def itemId = response.id
