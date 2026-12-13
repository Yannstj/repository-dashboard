@stats
Feature: Series and movie statistics

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    # Years 2001-2022 are used by no other feature; the first scenario also uses year +/- 1, hence the gaps

  Scenario: counts movies and shows watched in the year, per month
    * def statsYear = 2013
    * call read('classpath:karate/common/create-media.feature') { mediaKind: 'movie', mediaWatchedOn: '#(statsYear + "-01-15")', mediaRating: 7 }
    * call read('classpath:karate/common/create-media.feature') { mediaKind: 'movie', mediaWatchedOn: '#(statsYear + "-04-01")', mediaRating: 9 }
    * call read('classpath:karate/common/create-media.feature') { mediaKind: 'tv', mediaWatchedOn: '#(statsYear + "-04-30")', mediaRating: 8 }
    * call read('classpath:karate/common/create-media.feature') { mediaKind: 'tv', mediaWatchedOn: '#((statsYear + 1) + "-01-01")', mediaRating: 2 }
    * call read('classpath:karate/common/create-media.feature') { mediaKind: 'tv', mediaWatchedOn: '#(statsYear + "-05-01")', mediaStatus: 'watching', mediaRating: 2 }

    Given path 'stats', 'media'
    And param year = statsYear
    When method get
    Then status 200
    And match response == { year: '#(statsYear)', movies: 2, tvShows: 1, averageRating: 4.0, perMonth: [1, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0] }

  Scenario: converts half stars to stars, ignoring unrated titles
    * def statsYear = 2016
    * call read('classpath:karate/common/create-media.feature') { mediaKind: 'movie', mediaWatchedOn: '#(statsYear + "-02-01")', mediaRating: 7 }
    * call read('classpath:karate/common/create-media.feature') { mediaKind: 'movie', mediaWatchedOn: '#(statsYear + "-02-02")', mediaRating: 8 }
    * call read('classpath:karate/common/create-media.feature') { mediaKind: 'tv', mediaWatchedOn: '#(statsYear + "-02-03")', mediaRating: 0 }

    Given path 'stats', 'media'
    And param year = statsYear
    When method get
    Then status 200
    And match response == { year: '#(statsYear)', movies: 2, tvShows: 1, averageRating: 3.8, perMonth: [0, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0] }

  Scenario: has no average when no watched title is rated
    * def statsYear = 2019
    * call read('classpath:karate/common/create-media.feature') { mediaWatchedOn: '#(statsYear + "-12-25")', mediaRating: 0 }

    Given path 'stats', 'media'
    And param year = statsYear
    When method get
    Then status 200
    And match response == { year: '#(statsYear)', movies: 0, tvShows: 1, averageRating: null, perMonth: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1] }

  Scenario: returns zeros for a year without watched titles
    * def statsYear = 2022
    Given path 'stats', 'media'
    And param year = statsYear
    When method get
    Then status 200
    And match response == { year: '#(statsYear)', movies: 0, tvShows: 0, averageRating: null, perMonth: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0] }

  Scenario Outline: rejects year <year>
    Given path 'stats', 'media'
    And param year = '<year>'
    When method get
    Then status 400

    Examples:
      | year |
      | 1999 |
      | 2101 |
      | abc  |

  Scenario: rejects a missing year
    Given path 'stats', 'media'
    When method get
    Then status 400
