@security
Feature: Authentication

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def problem = { type: 'about:blank', title: 'Unauthorized', status: 401, detail: 'Authentication required' }
    * def base64Url = function(text) { return Java.type('java.util.Base64').getUrlEncoder().withoutPadding().encodeToString(new (Java.type('java.lang.String'))(text).getBytes('UTF-8')) }
    * def fromBase64Url = function(part) { return new (Java.type('java.lang.String'))(Java.type('java.util.Base64').getUrlDecoder().decode(part), 'UTF-8') }
    # Keeps the header and the signature of a real token but rewrites some claims
    * def tamper = function(token, changes) { var parts = token.split('.'); var claims = JSON.parse(fromBase64Url(parts[1])); for (var key in changes) { claims[key] = changes[key] } return parts[0] + '.' + base64Url(JSON.stringify(claims)) + '.' + parts[2] }

  Scenario Outline: refuses a request without token on <route>
    * configure headers = null
    Given path '<route>'
    When method get
    Then status 401
    And match header Content-Type contains 'application/problem+json'
    And match header WWW-Authenticate == 'Bearer'
    And match response == problem

    Examples:
      | route                      |
      | habits                     |
      | habits/entries             |
      | check-ins/2026-12-12       |
      | calendar-events            |
      | calendar-periods           |
      | master-todos               |
      | planner/weeks/2026-12-07   |
      | journal-entries            |
      | priority-habits            |
      | note-to-self               |
      | goals                      |
      | vision-board-images        |
      | workout-routine            |
      | meal-ideas                 |
      | grocery-items              |
      | recipes                    |
      | books                      |
      | reading-list-items         |
      | media                      |
      | trips                      |
      | bucket-list-items          |
      | packing-items              |
      | images                     |
      | stats/habits               |

  Scenario: refuses a write without token (no CSRF token needed, only the Bearer token)
    * configure headers = null
    Given path 'journal-entries'
    And request { title: 'Sans jeton', content: 'Refusé' }
    When method post
    Then status 401
    And match response == problem

  Scenario Outline: refuses <description>
    * configure headers = { Authorization: 'Bearer <invalidToken>' }
    Given path 'journal-entries'
    When method get
    Then status 401
    And match response == problem

    Examples:
      | description                       | invalidToken                                                                  |
      | a malformed token                 | not-a-jwt                                                                     |
      | an unsigned token (alg none)      | eyJhbGciOiJub25lIn0.eyJzdWIiOiIwMDAwMDAwMC0wMDAwLTAwMDAtMDAwMC0wMDAwMDAwMDAwMDAifQ. |

  Scenario: refuses a token whose claims were altered after signing
    * def forgedToken = tamper(aliceToken, { sub: '00000000-0000-0000-0000-000000000001' })
    * configure headers = { Authorization: '#("Bearer " + forgedToken)' }
    Given path 'journal-entries'
    When method get
    Then status 401
    And match response == problem

  Scenario: refuses a token with altered claims (exp), invalid signature
    * def expiredToken = tamper(aliceToken, { exp: 1000000000 })
    * configure headers = { Authorization: '#("Bearer " + expiredToken)' }
    Given path 'journal-entries'
    When method get
    Then status 401

  Scenario: refuses a token with altered claims (iss), invalid signature
    * def foreignToken = tamper(aliceToken, { iss: 'http://evil.example/realms/dashboard' })
    * configure headers = { Authorization: '#("Bearer " + foreignToken)' }
    Given path 'journal-entries'
    When method get
    Then status 401

  Scenario: refuses a valid token sent with another scheme
    * configure headers = { Authorization: '#("Basic " + aliceToken)' }
    Given path 'journal-entries'
    When method get
    Then status 401

  Scenario: accepts a valid token
    Given path 'journal-entries'
    When method get
    Then status 200
