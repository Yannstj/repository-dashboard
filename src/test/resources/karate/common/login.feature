@ignore
Feature: Logs a user in to the test Keycloak (password grant) and returns accessToken

  Scenario:
    Given url karate.properties['app.keycloakUrl'] + '/realms/dashboard/protocol/openid-connect/token'
    And form field grant_type = 'password'
    And form field client_id = 'dashboard-test'
    And form field username = username
    And form field password = password
    When method post
    Then status 200
    * def accessToken = response.access_token
