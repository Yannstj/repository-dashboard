@ignore
Feature: Creates a reading list row, reusable by other scenarios

  Scenario:
    * def readingList = karate.get('readingList', 'current')
    * def readingEmoji = karate.get('readingEmoji', '📖')
    * def readingText = karate.get('readingText', 'Orgueil et Préjugés')

    Given url baseUrl
    And path 'reading-list-items'
    And request { list: '#(readingList)', emoji: '#(readingEmoji)', text: '#(readingText)' }
    When method post
    Then status 201
    * def readingItemId = response.id
