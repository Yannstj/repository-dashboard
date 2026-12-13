@ignore
Feature: Ajout d'une image au vision board, réutilisable par les autres scénarios

  Scenario:
    * def visionImageUrl = karate.get('visionImageUrl', 'https://exemple.fr/collage.jpg')

    Given url baseUrl
    And path 'vision-board-images'
    And request { imageUrl: '#(visionImageUrl)' }
    When method post
    Then status 201
    * def visionImageId = response.id
