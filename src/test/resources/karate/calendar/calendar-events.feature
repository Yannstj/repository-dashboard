@calendar
Feature: Événements du calendrier

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * def eventYear = uniqueYear()
    * def eventDate = eventYear + '-05-10'

  Scenario: crée un événement puis le retrouve dans son mois
    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventTitle: 'Dentiste', eventStatus: 'in_progress', eventComment: 'Apporter la carte' }

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response == [{ id: '#(createdEvent.eventId)', calendar: 'general', date: '#(eventDate)', title: 'Dentiste', status: 'in_progress', comment: 'Apporter la carte' }]

  Scenario: utilise le statut planned et un commentaire vide par défaut
    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: 'Sans détail' }
    When method post
    Then status 201
    * def eventId = response.id

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response == [{ id: '#(eventId)', calendar: 'general', date: '#(eventDate)', title: 'Sans détail', status: 'planned', comment: '' }]

  Scenario: ne liste que les événements du mois demandé, triés par date puis titre
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventYear + "-05-31")', eventTitle: 'Fin de mois' }
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventYear + "-06-01")', eventTitle: 'Mois suivant' }
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventYear + "-05-02")', eventTitle: 'B' }
    * call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventYear + "-05-02")', eventTitle: 'A' }

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response[*].title == ['A', 'B', 'Fin de mois']

  Scenario: renvoie une liste vide pour un mois sans événement
    Given path 'calendar-events'
    And param month = eventYear + '-01'
    When method get
    Then status 200
    And match response == []

  Scenario: modifie le titre, le statut et le commentaire sans changer la date
    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)' }

    Given path 'calendar-events', createdEvent.eventId
    And request { title: 'Dentiste annulé', status: 'not_started', comment: 'À replanifier' }
    When method put
    Then status 204

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response == [{ id: '#(createdEvent.eventId)', calendar: 'general', date: '#(eventDate)', title: 'Dentiste annulé', status: 'not_started', comment: 'À replanifier' }]

  Scenario: supprime un événement
    * def createdEvent = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)' }

    Given path 'calendar-events', createdEvent.eventId
    When method delete
    Then status 204

    Given path 'calendar-events'
    And param month = eventYear + '-05'
    When method get
    Then status 200
    And match response == []

  Scenario: refuse un titre vide ou blanc
    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: '' }
    When method post
    Then status 400

    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: '   ' }
    When method post
    Then status 400

  Scenario: refuse un titre de plus de 100 caractères
    * def tooLongTitle = 'x'.repeat(101)

    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: '#(tooLongTitle)' }
    When method post
    Then status 400

  Scenario: refuse un statut inconnu
    Given path 'calendar-events'
    And request { date: '#(eventDate)', title: 'Dentiste', status: 'blocked' }
    When method post
    Then status 400
    And match response.detail == 'Unknown event status: blocked'

  Scenario: refuse une requête sans titre ou sans date
    Given path 'calendar-events'
    And request { date: '#(eventDate)' }
    When method post
    Then status 400

    Given path 'calendar-events'
    And request { title: 'Dentiste' }
    When method post
    Then status 400

  Scenario: refuse un mois invalide ou manquant
    Given path 'calendar-events'
    And param month = '2026-13'
    When method get
    Then status 400

    Given path 'calendar-events'
    When method get
    Then status 400

  Scenario: renvoie 404 pour un événement inconnu
    Given path 'calendar-events', unknownId
    And request { title: 'Fantôme' }
    When method put
    Then status 404

    Given path 'calendar-events', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'calendar-events', 'pas-un-uuid'
    When method delete
    Then status 400

  Scenario: sépare le calendrier général et celui des workouts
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
    And match response == [{ id: '#(workoutEvent.eventId)', calendar: 'workouts', date: '#(eventDate)', title: 'Course', status: 'planned', comment: '' }]

  Scenario: garde le calendrier d'un événement modifié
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

  Scenario: refuse un calendrier inconnu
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
