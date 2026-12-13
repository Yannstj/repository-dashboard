@security
Feature: Resources are private to each user

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: journal entries
    * def created = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: 'Secret' }
    * def entryId = created.entryId
    * configure headers = bob

    Given path 'journal-entries'
    When method get
    Then status 200
    And match response[*].id !contains entryId

    Given path 'journal-entries', entryId
    When method get
    Then status 404

    Given path 'journal-entries', entryId
    And request { title: 'Piraté', content: 'Piraté' }
    When method put
    Then status 404

    Given path 'journal-entries', entryId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'journal-entries', entryId
    When method get
    Then status 200
    And match response.title == 'Secret'

  Scenario: goals
    * def created = call read('classpath:karate/common/create-goal.feature') { goalTitle: 'Objectif secret' }
    * def goalId = created.goalId
    * configure headers = bob

    Given path 'goals'
    When method get
    Then status 200
    And match response[*].id !contains goalId

    Given path 'goals', goalId
    And request { horizon: 'long_term', emoji: '💥', title: 'Piraté', imageUrl: '', status: 'on_hold' }
    When method put
    Then status 404

    Given path 'goals', goalId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'goals'
    When method get
    Then status 200
    * def found = karate.filter(response, function(item) { return item.id == goalId })
    And match found[*].title == ['Objectif secret']

  Scenario: books
    * def created = call read('classpath:karate/common/create-book.feature') { bookTitle: 'Livre secret' }
    * def bookId = created.bookId
    * configure headers = bob

    Given path 'books'
    When method get
    Then status 200
    And match response[*].id !contains bookId

    Given path 'books', bookId
    And request { title: 'Piraté', author: 'Bob', coverUrl: '', genre: '', rating: 1, finishedOn: null, review: '' }
    When method put
    Then status 404

    Given path 'books', bookId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'books'
    When method get
    Then status 200
    * def found = karate.filter(response, function(item) { return item.id == bookId })
    And match found[*].title == ['Livre secret']

  Scenario: media
    * def created = call read('classpath:karate/common/create-media.feature') { mediaTitle: 'Film secret' }
    * def mediaId = created.mediaId
    * configure headers = bob

    Given path 'media'
    When method get
    Then status 200
    And match response[*].id !contains mediaId

    Given path 'media', mediaId
    And request { title: 'Piraté', posterUrl: '', genre: '', rating: 1, status: 'watchlist', watchedOn: null, review: '' }
    When method put
    Then status 404

    Given path 'media', mediaId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'media'
    When method get
    Then status 200
    * def found = karate.filter(response, function(item) { return item.id == mediaId })
    And match found[*].title == ['Film secret']

  Scenario: trips
    * def created = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Voyage secret' }
    * def tripId = created.tripId
    * configure headers = bob

    Given path 'trips'
    When method get
    Then status 200
    And match response[*].id !contains tripId

    Given path 'trips', tripId
    And request { title: 'Piraté', imageUrl: '', startDate: '2027-01-01', endDate: '2027-01-02', tag: 'work' }
    When method put
    Then status 404

    Given path 'trips', tripId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'trips'
    When method get
    Then status 200
    * def found = karate.filter(response, function(item) { return item.id == tripId })
    And match found[*].title == ['Voyage secret']

  Scenario: planner tasks
    * def weekStart = uniqueMonday()
    * def created = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskLabel: 'Tâche secrète' }
    * def taskId = created.taskId
    * configure headers = bob

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks == []

    Given path 'planner', 'tasks', taskId
    And request { label: 'Piratée', done: true }
    When method put
    Then status 404

    Given path 'planner', 'tasks', taskId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks[*].label == ['Tâche secrète']
