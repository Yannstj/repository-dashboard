@ignore
Feature: Creates a calendar period, reusable by other scenarios

  Scenario:
    * def periodYear = karate.get('periodYear', uniqueYear())
    * def periodLabel = karate.get('periodLabel', 'Vacances')
    * def periodColor = karate.get('periodColor', 'pink')
    * def periodStartDate = karate.get('periodStartDate', periodYear + '-07-10')
    * def periodEndDate = karate.get('periodEndDate', periodYear + '-07-24')

    Given url baseUrl
    And path 'calendar-periods'
    And request { label: '#(periodLabel)', color: '#(periodColor)', startDate: '#(periodStartDate)', endDate: '#(periodEndDate)' }
    When method post
    Then status 201
    * def periodId = response.id
