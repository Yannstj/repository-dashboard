@security
Feature: Public routes and security headers

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * configure headers = null

  Scenario Outline: serves <route> without token
    Given path '<route>'
    When method get
    Then status 200

    Examples:
      | route                    |
      | swagger-ui.html          |
      | swagger-ui/index.html    |
      | v3/api-docs              |

  Scenario: protects the API responses with security headers
    * configure headers = alice
    Given path 'journal-entries'
    When method get
    Then status 200
    And match header X-Content-Type-Options == 'nosniff'
    And match header X-Frame-Options == 'DENY'
    And match header Cache-Control contains 'no-store'
    And match header Referrer-Policy == 'no-referrer'
