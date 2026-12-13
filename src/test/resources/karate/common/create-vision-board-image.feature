@ignore
Feature: Adds an image to the vision board, reusable by other scenarios

  Scenario:
    * def visionImageUrl = karate.get('visionImageUrl', 'https://exemple.fr/collage.jpg')

    Given url baseUrl
    And path 'vision-board-images'
    And request { imageUrl: '#(visionImageUrl)' }
    When method post
    Then status 201
    * def visionImageId = response.id
