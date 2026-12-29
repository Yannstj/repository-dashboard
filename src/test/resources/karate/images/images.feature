@images
Feature: Uploaded images (banner, profile photo)

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def fixtureBytes = function(name) { return karate.readAsBytes('classpath:karate/fixtures/' + name) }

  Scenario: uploads a banner, lists it and reads it back unchanged
    * def uploaded = call read('classpath:karate/common/upload-image.feature') { imageKind: 'banner' }

    Given path 'images'
    And param kind = 'banner'
    When method get
    Then status 200
    And match response == [{ id: '#(uploaded.uploadedImageId)', kind: 'banner' }]

    Given path 'images', uploaded.uploadedImageId
    When method get
    Then status 200
    And match header Content-Type == 'image/png'
    And match header Cache-Control contains 'immutable'
    And match responseBytes == fixtureBytes('pixel.png')

  Scenario Outline: accepts a <file> image
    * def uploaded = call read('classpath:karate/common/upload-image.feature') { imageKind: 'profile', imageFile: '<file>', imageContentType: '<type>' }

    Given path 'images', uploaded.uploadedImageId
    When method get
    Then status 200
    And match header Content-Type == '<type>'
    And match responseBytes == fixtureBytes('<file>')

    Examples:
      | file       | type       |
      | pixel.jpg  | image/jpeg |
      | pixel.webp | image/webp |
      | pixel.avif | image/avif |

  Scenario: a new upload replaces the previous image of the same kind
    * def first = call read('classpath:karate/common/upload-image.feature') { imageKind: 'banner' }
    * def second = call read('classpath:karate/common/upload-image.feature') { imageKind: 'banner', imageFile: 'pixel.jpg', imageContentType: 'image/jpeg' }
    * match second.uploadedImageId != first.uploadedImageId

    Given path 'images'
    And param kind = 'banner'
    When method get
    Then status 200
    And match response == [{ id: '#(second.uploadedImageId)', kind: 'banner' }]

    Given path 'images', first.uploadedImageId
    When method get
    Then status 404

  Scenario: the banner and the profile photo are independent
    * def banner = call read('classpath:karate/common/upload-image.feature') { imageKind: 'banner' }
    * def profile = call read('classpath:karate/common/upload-image.feature') { imageKind: 'profile' }

    Given path 'images'
    When method get
    Then status 200
    And match response contains { id: '#(banner.uploadedImageId)', kind: 'banner' }
    And match response contains { id: '#(profile.uploadedImageId)', kind: 'profile' }

    Given path 'images'
    And param kind = 'banner'
    When method delete
    Then status 204

    Given path 'images', profile.uploadedImageId
    When method get
    Then status 200

  Scenario Outline: the <themeKind> banner is independent of the banner
    * def banner = call read('classpath:karate/common/upload-image.feature') { imageKind: 'banner' }
    * def themeBanner = call read('classpath:karate/common/upload-image.feature') { imageKind: '<themeKind>', imageFile: 'pixel.jpg', imageContentType: 'image/jpeg' }

    Given path 'images'
    And param kind = '<themeKind>'
    When method get
    Then status 200
    And match response == [{ id: '#(themeBanner.uploadedImageId)', kind: '<themeKind>' }]

    # Resetting the banner leaves the theme one alone
    Given path 'images'
    And param kind = 'banner'
    When method delete
    Then status 204

    Given path 'images', themeBanner.uploadedImageId
    When method get
    Then status 200
    And match header Content-Type == 'image/jpeg'

    Given path 'images', banner.uploadedImageId
    When method get
    Then status 404

    Examples:
      | themeKind   |
      | banner_sand |
      | banner_dark |

  Scenario: resetting removes the image and is idempotent
    * def uploaded = call read('classpath:karate/common/upload-image.feature') { imageKind: 'banner' }

    Given path 'images'
    And param kind = 'banner'
    When method delete
    Then status 204

    Given path 'images'
    And param kind = 'banner'
    When method get
    Then status 200
    And match response == []

    Given path 'images', uploaded.uploadedImageId
    When method get
    Then status 404

    Given path 'images'
    And param kind = 'banner'
    When method delete
    Then status 204

  Scenario: refuses a text file that pretends to be a PNG
    Given path 'images'
    And param kind = 'banner'
    And multipart file file = { read: 'classpath:karate/fixtures/not-an-image.png', filename: 'banner.png', contentType: 'image/png' }
    When method put
    Then status 400
    And match response.detail == 'Image must be a JPEG, PNG, WebP or AVIF file'

  Scenario: refuses an SVG, which can carry a script
    Given path 'images'
    And param kind = 'banner'
    And multipart file file = { read: 'classpath:karate/fixtures/image.svg', filename: 'banner.svg', contentType: 'image/svg+xml' }
    When method put
    Then status 400
    And match response.detail == 'Image must be a JPEG, PNG, WebP or AVIF file'

  Scenario: refuses an empty file
    Given path 'images'
    And param kind = 'banner'
    And multipart file file = { read: 'classpath:karate/fixtures/empty.png', filename: 'banner.png', contentType: 'image/png' }
    When method put
    Then status 400
    And match response.detail == 'Image must not be empty'

  Scenario: refuses a file larger than 5 MB
    * def oversizedBytes = new (Java.type('byte[]'))(6 * 1024 * 1024)
    Given path 'images'
    And param kind = 'banner'
    And multipart file file = { value: '#(oversizedBytes)', filename: 'banner.png', contentType: 'image/png' }
    When method put
    Then status 413
    And match response.detail == 'Image must not exceed 5 MB'

  Scenario: refuses a request without file
    Given path 'images'
    And param kind = 'banner'
    And multipart field comment = 'no file here'
    When method put
    Then status 400

  Scenario: refuses an unknown kind when listing
    Given path 'images'
    And param kind = 'avatar'
    When method get
    Then status 400
    And match response.detail == 'Unknown image kind: avatar'

  Scenario: refuses an unknown kind on upload and reset
    Given path 'images'
    And param kind = 'avatar'
    And multipart file file = { read: 'classpath:karate/fixtures/pixel.png', filename: 'a.png', contentType: 'image/png' }
    When method put
    Then status 400
    And match response.detail == 'Unknown image kind: avatar'

    Given path 'images'
    And param kind = 'avatar'
    When method delete
    Then status 400

  Scenario: an unknown image is not found
    Given path 'images', unknownId
    When method get
    Then status 404

  Scenario: refuses a malformed image ID
    Given path 'images', 'not-a-uuid'
    When method get
    Then status 400
