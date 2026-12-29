@calendar-periods
Feature: Calendar periods

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def periodYear = uniqueYear()

  Scenario: creates a period then finds it in the months it covers
    * def createdPeriod = call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)', periodLabel: 'Vacances', periodColor: 'pink', periodStartDate: '#(periodYear + "-07-25")', periodEndDate: '#(periodYear + "-08-08")' }

    Given path 'calendar-periods'
    And param month = periodYear + '-07'
    When method get
    Then status 200
    And match response == [{ id: '#(createdPeriod.periodId)', label: 'Vacances', color: 'pink', startDate: '#(periodYear + "-07-25")', endDate: '#(periodYear + "-08-08")' }]

    Given path 'calendar-periods'
    And param month = periodYear + '-08'
    When method get
    Then status 200
    And match response[*].id == ['#(createdPeriod.periodId)']

  Scenario: lists only the periods that touch the month, sorted by start date then label
    * call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)', periodLabel: 'Avant', periodStartDate: '#(periodYear + "-04-20")', periodEndDate: '#(periodYear + "-04-30")' }
    * call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)', periodLabel: 'Après', periodStartDate: '#(periodYear + "-06-01")', periodEndDate: '#(periodYear + "-06-05")' }
    * call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)', periodLabel: 'B', periodStartDate: '#(periodYear + "-05-10")', periodEndDate: '#(periodYear + "-05-12")' }
    * call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)', periodLabel: 'A', periodStartDate: '#(periodYear + "-05-10")', periodEndDate: '#(periodYear + "-05-12")' }
    * call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)', periodLabel: 'Du mois précédent', periodStartDate: '#(periodYear + "-04-28")', periodEndDate: '#(periodYear + "-05-02")' }

    Given path 'calendar-periods'
    And param month = periodYear + '-05'
    When method get
    Then status 200
    And match response[*].label == ['Du mois précédent', 'A', 'B']

  Scenario: returns an empty list for a month without periods
    Given path 'calendar-periods'
    And param month = periodYear + '-01'
    When method get
    Then status 200
    And match response == []

  Scenario: accepts a one-day period
    * def createdPeriod = call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)', periodLabel: 'Pont', periodColor: 'blue', periodStartDate: '#(periodYear + "-05-08")', periodEndDate: '#(periodYear + "-05-08")' }

    Given path 'calendar-periods'
    And param month = periodYear + '-05'
    When method get
    Then status 200
    And match response == [{ id: '#(createdPeriod.periodId)', label: 'Pont', color: 'blue', startDate: '#(periodYear + "-05-08")', endDate: '#(periodYear + "-05-08")' }]

  Scenario: replaces all fields of a period
    * def createdPeriod = call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)' }

    Given path 'calendar-periods', createdPeriod.periodId
    And request { label: 'Cours', color: 'violet', startDate: '#(periodYear + "-09-01")', endDate: '#(periodYear + "-09-15")' }
    When method put
    Then status 204

    Given path 'calendar-periods'
    And param month = periodYear + '-09'
    When method get
    Then status 200
    And match response == [{ id: '#(createdPeriod.periodId)', label: 'Cours', color: 'violet', startDate: '#(periodYear + "-09-01")', endDate: '#(periodYear + "-09-15")' }]

    Given path 'calendar-periods'
    And param month = periodYear + '-07'
    When method get
    Then status 200
    And match response == []

  Scenario: deletes a period
    * def createdPeriod = call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)' }

    Given path 'calendar-periods', createdPeriod.periodId
    When method delete
    Then status 204

    Given path 'calendar-periods'
    And param month = periodYear + '-07'
    When method get
    Then status 200
    And match response == []

  Scenario: rejects an empty label or one longer than 50 characters
    * def tooLongLabel = 'x'.repeat(51)

    Given path 'calendar-periods'
    And request { label: '  ', color: 'pink', startDate: '#(periodYear + "-07-10")', endDate: '#(periodYear + "-07-24")' }
    When method post
    Then status 400

    Given path 'calendar-periods'
    And request { label: '#(tooLongLabel)', color: 'pink', startDate: '#(periodYear + "-07-10")', endDate: '#(periodYear + "-07-24")' }
    When method post
    Then status 400

  Scenario: rejects an end date before the start date
    Given path 'calendar-periods'
    And request { label: 'Incohérente', color: 'pink', startDate: '#(periodYear + "-07-24")', endDate: '#(periodYear + "-07-10")' }
    When method post
    Then status 400
    And match response.detail == 'End date must not be before start date'

    * def createdPeriod = call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)' }
    Given path 'calendar-periods', createdPeriod.periodId
    And request { label: 'Incohérente', color: 'pink', startDate: '#(periodYear + "-07-24")', endDate: '#(periodYear + "-07-10")' }
    When method put
    Then status 400

  Scenario: rejects missing or malformed dates
    Given path 'calendar-periods'
    And request { label: 'Sans dates', color: 'pink' }
    When method post
    Then status 400

    Given path 'calendar-periods'
    And request { label: 'Sans fin', color: 'pink', startDate: '#(periodYear + "-07-10")' }
    When method post
    Then status 400

    Given path 'calendar-periods'
    And request { label: 'Mal formée', color: 'pink', startDate: 'demain', endDate: '#(periodYear + "-07-24")' }
    When method post
    Then status 400

  Scenario: rejects an unknown or missing color
    Given path 'calendar-periods'
    And request { label: 'Couleur', color: 'black', startDate: '#(periodYear + "-07-10")', endDate: '#(periodYear + "-07-24")' }
    When method post
    Then status 400
    And match response.detail == 'Unknown period color: black'

    Given path 'calendar-periods'
    And request { label: 'Sans couleur', startDate: '#(periodYear + "-07-10")', endDate: '#(periodYear + "-07-24")' }
    When method post
    Then status 400

  Scenario: rejects a missing or malformed month
    Given path 'calendar-periods'
    When method get
    Then status 400

    Given path 'calendar-periods'
    And param month = 'decembre'
    When method get
    Then status 400

  Scenario: returns 404 for an unknown period
    Given path 'calendar-periods', unknownId
    And request { label: 'Inconnue', color: 'pink', startDate: '#(periodYear + "-07-10")', endDate: '#(periodYear + "-07-24")' }
    When method put
    Then status 404

    Given path 'calendar-periods', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'calendar-periods', 'pas-un-uuid'
    When method delete
    Then status 400
