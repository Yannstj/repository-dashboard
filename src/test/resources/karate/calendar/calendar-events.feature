@calendar
Feature: Calendar events

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def eventYear = uniqueYear()
    * def eventDate = eventYear + '-05-10'

  Scenario: creates an event then finds it in its month
    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventTitle: 'Dentiste', eventStatus: 'in_progress', eventComment: 'Apporter la carte' }

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response == [{ id: '#(createdEvent.eventId)', calendar: 'general', date: '#(eventDate)', startTime: null, endTime: null, title: 'Dentiste', status: 'in_progress', comment: 'Apporter la carte' }]

  Scenario: defaults to status planned and an empty comment
    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: 'Sans détail' }
    When method post
    Then status 201
    * def eventId = response.id

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response == [{ id: '#(eventId)', calendar: 'general', date: '#(eventDate)', startTime: null, endTime: null, title: 'Sans détail', status: 'planned', comment: '' }]

  Scenario: lists only the events of the requested month, sorted by date then title
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventYear + "-05-31")', eventTitle: 'Fin de mois' }
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventYear + "-06-01")', eventTitle: 'Mois suivant' }
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventYear + "-05-02")', eventTitle: 'B' }
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventYear + "-05-02")', eventTitle: 'A' }

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response[*].title == ['A', 'B', 'Fin de mois']

  Scenario: returns an empty list for a month without events
    Given path 'calendar-events'
    And param month = eventYear + '-01'
    When method get
    Then status 200
    And match response == []

  Scenario: updates the times, title, status and comment without changing the date
    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)' }

    Given path 'calendar-events', createdEvent.eventId
    And request { startTime: '09:00', endTime: '09:45', title: 'Dentiste annulé', status: 'not_started', comment: 'À replanifier' }
    When method put
    Then status 204

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response == [{ id: '#(createdEvent.eventId)', calendar: 'general', date: '#(eventDate)', startTime: '09:00', endTime: '09:45', title: 'Dentiste annulé', status: 'not_started', comment: 'À replanifier' }]

  Scenario: creates an event with times and clears them with an update
    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventStartTime: '14:30', eventEndTime: '15:30' }

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response[0] contains { id: '#(createdEvent.eventId)', startTime: '14:30', endTime: '15:30' }

    Given path 'calendar-events', createdEvent.eventId
    And request { title: 'Dentiste' }
    When method put
    Then status 204

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response[0] contains { id: '#(createdEvent.eventId)', startTime: null, endTime: null }

  Scenario: accepts a start time without end time and keeps the minutes only
    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventStartTime: '08:15:42' }

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response[0] contains { id: '#(createdEvent.eventId)', startTime: '08:15', endTime: null }

  Scenario: sorts the events of a day by start time, those without time last
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventTitle: 'A sans heure' }
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventTitle: 'Z tard', eventStartTime: '18:00' }
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventTitle: 'B tôt', eventStartTime: '07:30' }

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response[*].title == ['B tôt', 'Z tard', 'A sans heure']

  Scenario: rejects an end time without start time or before the start time
    Given path 'calendar-events'
    And request { date: '#(eventDate)', endTime: '10:00', title: 'Sans début' }
    When method post
    Then status 400
    And match response.detail == 'An end time needs a start time'

    Given path 'calendar-events'
    And request { date: '#(eventDate)', startTime: '10:00', endTime: '09:00', title: 'À l\'envers' }
    When method post
    Then status 400
    And match response.detail == 'End time must not be before start time'

    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)' }
    Given path 'calendar-events', createdEvent.eventId
    And request { startTime: '10:00', endTime: '09:00', title: 'À l\'envers' }
    When method put
    Then status 400

  Scenario: rejects a malformed time
    Given path 'calendar-events'
    And request { date: '#(eventDate)', startTime: 'midi', title: 'Mal formée' }
    When method post
    Then status 400

  Scenario: deletes an event
    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)' }

    Given path 'calendar-events', createdEvent.eventId
    When method delete
    Then status 204

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response == []

  Scenario: rejects an empty or blank title
    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: '' }
    When method post
    Then status 400

    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: '   ' }
    When method post
    Then status 400

  Scenario: rejects a title longer than 100 characters
    * def tooLongTitle = 'x'.repeat(101)

    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: '#(tooLongTitle)' }
    When method post
    Then status 400

  Scenario: rejects an unknown status
    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: 'Dentiste', status: 'blocked' }
    When method post
    Then status 400
    And match response.detail == 'Unknown event status: blocked'

  Scenario: rejects a request without title or date
    Given path 'calendar-events'
    And request { date: '#(eventDate)' }
    When method post
    Then status 400

    Given path 'calendar-events'
    And request { title: 'Dentiste' }
    When method post
    Then status 400

  Scenario: rejects an invalid or missing month
    Given path 'calendar-events'
    And param month = '2026-13'
    When method get
    Then status 400

    Given path 'calendar-events'
    When method get
    Then status 400

  Scenario: returns 404 for an unknown event
    Given path 'calendar-events', unknownId
    And request { title: 'Fantôme' }
    When method put
    Then status 404

    Given path 'calendar-events', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'calendar-events', 'pas-un-uuid'
    When method delete
    Then status 400

  Scenario: separates the general calendar from the workouts calendar
    * def generalEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventTitle: 'Dentiste' }
    * def workoutEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventTitle: 'Course', eventCalendar: 'workouts' }

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response[*].id == ['#(generalEvent.eventId)']

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    And param calendar = 'workouts'
    When method get
    Then status 200
    And match response == [{ id: '#(workoutEvent.eventId)', calendar: 'workouts', date: '#(eventDate)', startTime: null, endTime: null, title: 'Course', status: 'planned', comment: '' }]

  Scenario: keeps the calendar of an updated event
    * def workoutEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventCalendar: 'workouts' }

    Given path 'calendar-events', workoutEvent.eventId
    And request { title: 'Natation' }
    When method put
    Then status 204

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    And param calendar = 'workouts'
    When method get
    Then status 200
    And match response[*].title == ['Natation']

  Scenario: rejects an unknown calendar
    Given path 'calendar-events'
    And param month = eventYear + '-05'
    And param calendar = 'family'
    When method get
    Then status 400
    And match response.detail == 'Unknown calendar: family'

    Given path 'calendar-events'
    And request { calendar: 'family', date: '#(eventDate)', title: 'Dentiste' }
    When method post
    Then status 400
    And match response.detail == 'Unknown calendar: family'
