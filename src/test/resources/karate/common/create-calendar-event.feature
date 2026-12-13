@ignore
Feature: Création d'un événement du calendrier, réutilisable par les autres scénarios

  Scenario:
    * def eventCalendar = karate.get('eventCalendar', 'general')
    * def eventDate = karate.get('eventDate', uniqueYear() + '-05-10')
    * def eventTitle = karate.get('eventTitle', 'Dentiste')
    * def eventStatus = karate.get('eventStatus', 'planned')
    * def eventComment = karate.get('eventComment', '')

    Given url baseUrl
    And path 'calendar-events'
    And request { calendar: '#(eventCalendar)', date: '#(eventDate)', title: '#(eventTitle)', status: '#(eventStatus)', comment: '#(eventComment)' }
    When method post
    Then status 201
    * def eventId = response.id
