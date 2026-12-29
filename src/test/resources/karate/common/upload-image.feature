@ignore
Feature: Uploads an image, reusable by other scenarios

  Scenario:
    * def imageKind = karate.get('imageKind', 'banner')
    * def imageFile = karate.get('imageFile', 'pixel.png')
    * def imageContentType = karate.get('imageContentType', 'image/png')
    * def fixturePath = 'classpath:karate/fixtures/' + imageFile
    * def upload = { read: '#(fixturePath)', filename: '#(imageFile)', contentType: '#(imageContentType)' }

    Given url baseUrl
    And path 'images'
    And param kind = imageKind
    And multipart file file = upload
    When method put
    Then status 200
    * def uploadedImageId = response.id
