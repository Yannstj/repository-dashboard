@stats
Feature: Book statistics

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    # Years 2001-2022 are used by no other feature; the first scenario also uses year +/- 1, hence the gaps

  Scenario: counts the books finished in the year, per month
    * def statsYear = 2001
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#(statsYear + "-03-05")', bookRating: 4 }
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#(statsYear + "-03-20")', bookRating: 5 }
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#(statsYear + "-12-31")', bookRating: 3 }
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#((statsYear + 1) + "-01-01")', bookRating: 1 }
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#((statsYear - 1) + "-12-31")', bookRating: 1 }
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: null, bookRating: 1 }

    Given path 'stats', 'books'
    And param year = statsYear
    When method get
    Then status 200
    And match response == { year: '#(statsYear)', total: 3, averageRating: 4.0, perMonth: [0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1] }

  Scenario: ignores unrated books in the average and rounds it to one decimal
    * def statsYear = 2004
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#(statsYear + "-01-10")', bookRating: 4 }
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#(statsYear + "-02-10")', bookRating: 4 }
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#(statsYear + "-02-11")', bookRating: 5 }
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#(statsYear + "-02-12")', bookRating: 0 }

    Given path 'stats', 'books'
    And param year = statsYear
    When method get
    Then status 200
    And match response == { year: '#(statsYear)', total: 4, averageRating: 4.3, perMonth: [1, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0] }

  Scenario: has no average when no finished book is rated
    * def statsYear = 2007
    * call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '#(statsYear + "-06-01")', bookRating: 0 }

    Given path 'stats', 'books'
    And param year = statsYear
    When method get
    Then status 200
    And match response == { year: '#(statsYear)', total: 1, averageRating: null, perMonth: [0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0] }

  Scenario: returns zeros for a year without books
    * def statsYear = 2010
    Given path 'stats', 'books'
    And param year = statsYear
    When method get
    Then status 200
    And match response == { year: '#(statsYear)', total: 0, averageRating: null, perMonth: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0] }

  Scenario Outline: rejects year <year>
    Given path 'stats', 'books'
    And param year = '<year>'
    When method get
    Then status 400

    Examples:
      | year |
      | 1999 |
      | 2101 |
      | abc  |

  Scenario: rejects a missing year
    Given path 'stats', 'books'
    When method get
    Then status 400
