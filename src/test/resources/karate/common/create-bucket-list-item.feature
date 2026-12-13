@ignore
Feature: Creates a bucket list item, reusable by other scenarios

  Scenario:
    * def itemLabel = karate.get('itemLabel', 'Voir les aurores boréales')

    Given url baseUrl
    And path 'bucket-list-items'
    And request { label: '#(itemLabel)' }
    When method post
    Then status 201
    * def itemId = response.id
