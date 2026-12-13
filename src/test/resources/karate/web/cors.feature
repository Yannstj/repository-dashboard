@web
Feature: CORS

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: allows the front-end origin on preflight
    Given path 'habits'
    And header Origin = 'http://localhost:5173'
    And header Access-Control-Request-Method = 'POST'
    And header Access-Control-Request-Headers = 'content-type'
    When method options
    Then status 200
    And match header Access-Control-Allow-Origin == 'http://localhost:5173'
    And match header Access-Control-Allow-Methods contains 'POST'

  Scenario: allows the Authorization header on preflight, which carries no token
    * configure headers = null
    Given path 'habits'
    And header Origin = 'http://localhost:5173'
    And header Access-Control-Request-Method = 'GET'
    And header Access-Control-Request-Headers = 'authorization,content-type'
    When method options
    Then status 200
    And match header Access-Control-Allow-Origin == 'http://localhost:5173'
    And match header Access-Control-Allow-Headers contains 'authorization'

  Scenario: rejects an unknown origin on preflight
    Given path 'habits'
    And header Origin = 'http://evil.example'
    And header Access-Control-Request-Method = 'POST'
    When method options
    Then status 403

  Scenario: returns the allowed origin on an actual request
    Given path 'habits'
    And param category = 'tracker'
    And header Origin = 'http://localhost:5173'
    When method get
    Then status 200
    And match header Access-Control-Allow-Origin == 'http://localhost:5173'

  Scenario Outline: allows method <method> on <resource> from the front end
    Given path '<resource>'
    And header Origin = 'http://localhost:5173'
    And header Access-Control-Request-Method = '<method>'
    And header Access-Control-Request-Headers = 'content-type'
    When method options
    Then status 200
    And match header Access-Control-Allow-Origin == 'http://localhost:5173'
    And match header Access-Control-Allow-Methods contains '<method>'

    Examples:
      | resource                 | method |
      | habits/some-habit-id     | DELETE |
      | check-ins/2026-12-12     | PUT    |
      | calendar-events/some-id  | DELETE |
      | master-todos/some-id     | PUT    |
      | planner/tasks/some-id    | DELETE |
      | journal-entries/some-id  | PUT    |
      | priority-habits/some-id  | DELETE |
