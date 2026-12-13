@ignore
Feature: One access token per test user, fetched once for the whole run (see config.feature)

  Scenario:
    * def aliceLogin = call read('classpath:karate/common/login.feature') { username: 'alice@test.local', password: 'alice-test-password' }
    * def bobLogin = call read('classpath:karate/common/login.feature') { username: 'bob@test.local', password: 'bob-test-password' }
    * def aliceToken = aliceLogin.accessToken
    * def bobToken = bobLogin.accessToken
