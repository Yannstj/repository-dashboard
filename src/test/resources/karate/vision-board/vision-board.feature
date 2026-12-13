@vision-board
Feature: Vision board

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: adds an image then finds it in the list
    * def addedImage = call read('classpath:karate/common/create-vision-board-image.feature') { visionImageUrl: 'https://exemple.fr/a.jpg' }

    Given path 'vision-board-images'
    When method get
    Then status 200
    And match response contains { id: '#(addedImage.visionImageId)', imageUrl: 'https://exemple.fr/a.jpg' }

  Scenario: appends new images at the end of the list
    * def firstImage = call read('classpath:karate/common/create-vision-board-image.feature') { visionImageUrl: 'https://exemple.fr/premiere.jpg' }
    * def secondImage = call read('classpath:karate/common/create-vision-board-image.feature') { visionImageUrl: 'https://exemple.fr/seconde.jpg' }

    Given path 'vision-board-images'
    When method get
    Then status 200
    * def ownImages = karate.jsonPath(response, "$[?(@.id=='" + firstImage.visionImageId + "' || @.id=='" + secondImage.visionImageId + "')]")
    And match ownImages[*].imageUrl == ['https://exemple.fr/premiere.jpg', 'https://exemple.fr/seconde.jpg']

  Scenario: removes an image
    * def addedImage = call read('classpath:karate/common/create-vision-board-image.feature')

    Given path 'vision-board-images', addedImage.visionImageId
    When method delete
    Then status 204

    Given path 'vision-board-images'
    When method get
    Then status 200
    And match response[*].id !contains addedImage.visionImageId

  Scenario: rejects a blank URL, a URL without http(s) or a missing URL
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

  Scenario: returns 404 for an unknown image
    Given path 'vision-board-images', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for an invalid id
    Given path 'vision-board-images', 'pas-un-uuid'
    When method delete
    Then status 400
