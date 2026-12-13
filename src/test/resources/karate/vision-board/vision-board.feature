@vision-board
Feature: Vision board

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: ajoute une image puis la retrouve dans la liste
    * def addedImage = call read('classpath:karate/common/create-vision-board-image.feature') { visionImageUrl: 'https://exemple.fr/a.jpg' }

    Given path 'vision-board-images'
    When method get
    Then status 200
    And match response contains { id: '#(addedImage.visionImageId)', imageUrl: 'https://exemple.fr/a.jpg' }

  Scenario: ajoute les nouvelles images en fin de liste
    * def firstImage = call read('classpath:karate/common/create-vision-board-image.feature') { visionImageUrl: 'https://exemple.fr/premiere.jpg' }
    * def secondImage = call read('classpath:karate/common/create-vision-board-image.feature') { visionImageUrl: 'https://exemple.fr/seconde.jpg' }

    Given path 'vision-board-images'
    When method get
    Then status 200
    * def ownImages = karate.jsonPath(response, "$[?(@.id=='" + firstImage.visionImageId + "' || @.id=='" + secondImage.visionImageId + "')]")
    And match ownImages[*].imageUrl == ['https://exemple.fr/premiere.jpg', 'https://exemple.fr/seconde.jpg']

  Scenario: retire une image
    * def addedImage = call read('classpath:karate/common/create-vision-board-image.feature')

    Given path 'vision-board-images', addedImage.visionImageId
    When method delete
    Then status 204

    Given path 'vision-board-images'
    When method get
    Then status 200
    And match response[*].id !contains addedImage.visionImageId

  Scenario: refuse une adresse vide, sans http(s) ou manquante
    Given path 'vision-board-images'
    And request { imageUrl: '   ' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must not be blank'

    Given path 'vision-board-images'
    And request { imageUrl: 'exemple.fr/a.jpg' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must start with http:// or https://'

    Given path 'vision-board-images'
    And request {}
    When method post
    Then status 400

  Scenario: renvoie 404 pour une image inconnue
    Given path 'vision-board-images', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant invalide
    Given path 'vision-board-images', 'pas-un-uuid'
    When method delete
    Then status 400
