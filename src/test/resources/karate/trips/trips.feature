@trips
Feature: Travel Plans - voyages

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée un voyage puis le retrouve dans la liste
    * def createdTrip = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Lisbonne', tripStartDate: '2027-03-12', tripEndDate: '2027-03-15', tripTag: 'family' }

    Given path 'trips'
    When method get
    Then status 200
    And match response contains { id: '#(createdTrip.tripId)', title: 'Lisbonne', imageUrl: 'https://exemple.fr/lisbonne.jpg', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }

  Scenario: trie les voyages par date de début puis par titre
    * def laterTrip = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Tri B', tripStartDate: '2031-06-01', tripEndDate: '2031-06-05' }
    * def sameDayTripB = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Tri Beta', tripStartDate: '2030-01-10', tripEndDate: '2030-01-12' }
    * def sameDayTripA = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Tri Alpha', tripStartDate: '2030-01-10', tripEndDate: '2030-01-12' }

    Given path 'trips'
    When method get
    Then status 200
    * def ownTrips = karate.jsonPath(response, "$[?(@.id=='" + laterTrip.tripId + "' || @.id=='" + sameDayTripB.tripId + "' || @.id=='" + sameDayTripA.tripId + "')]")
    And match ownTrips[*].title == ['Tri Alpha', 'Tri Beta', 'Tri B']

  Scenario: accepte un voyage d'un seul jour sans image
    * def createdTrip = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Escapade', tripImageUrl: '', tripStartDate: '2027-05-01', tripEndDate: '2027-05-01', tripTag: 'work' }

    Given path 'trips'
    When method get
    Then status 200
    And match response contains { id: '#(createdTrip.tripId)', title: 'Escapade', imageUrl: '', startDate: '2027-05-01', endDate: '2027-05-01', tag: 'work' }

  Scenario: crée un voyage sans image dans la requête
    Given path 'trips'
    And request { title: 'Sans image', startDate: '2027-05-01', endDate: '2027-05-02', tag: 'work' }
    When method post
    Then status 201
    * def createdTripId = response.id

    Given path 'trips'
    When method get
    Then status 200
    And match response contains { id: '#(createdTripId)', title: 'Sans image', imageUrl: '', startDate: '2027-05-01', endDate: '2027-05-02', tag: 'work' }

  Scenario: remplace tous les champs d'un voyage
    * def createdTrip = call read('classpath:karate/common/create-trip.feature')

    Given path 'trips', createdTrip.tripId
    And request { title: 'Tokyo', imageUrl: 'https://exemple.fr/tokyo.jpg', startDate: '2027-10-01', endDate: '2027-10-14', tag: 'work' }
    When method put
    Then status 204

    Given path 'trips'
    When method get
    Then status 200
    And match response contains { id: '#(createdTrip.tripId)', title: 'Tokyo', imageUrl: 'https://exemple.fr/tokyo.jpg', startDate: '2027-10-01', endDate: '2027-10-14', tag: 'work' }

  Scenario: supprime un voyage
    * def createdTrip = call read('classpath:karate/common/create-trip.feature')

    Given path 'trips', createdTrip.tripId
    When method delete
    Then status 204

    Given path 'trips'
    When method get
    Then status 200
    And match response[*].id !contains createdTrip.tripId

  Scenario: refuse un titre vide ou de plus de 100 caractères
    * def tooLongTitle = 'x'.repeat(101)

    Given path 'trips'
    And request { title: '  ', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }
    When method post
    Then status 400

    Given path 'trips'
    And request { title: '#(tooLongTitle)', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }
    When method post
    Then status 400

  Scenario: refuse une date de fin avant la date de début
    Given path 'trips'
    And request { title: 'Incohérent', startDate: '2027-03-15', endDate: '2027-03-12', tag: 'family' }
    When method post
    Then status 400
    And match response.detail == 'End date must not be before start date'

    * def createdTrip = call read('classpath:karate/common/create-trip.feature')
    Given path 'trips', createdTrip.tripId
    And request { title: 'Incohérent', startDate: '2027-03-15', endDate: '2027-03-12', tag: 'family' }
    When method put
    Then status 400

  Scenario: refuse des dates absentes ou mal formées
    Given path 'trips'
    And request { title: 'Sans dates', tag: 'family' }
    When method post
    Then status 400

    Given path 'trips'
    And request { title: 'Sans fin', startDate: '2027-03-12', tag: 'family' }
    When method post
    Then status 400

    Given path 'trips'
    And request { title: 'Mal formée', startDate: 'demain', endDate: '2027-03-15', tag: 'family' }
    When method post
    Then status 400

  Scenario: refuse une image qui n'est pas en http(s)
    Given path 'trips'
    And request { title: 'Image', imageUrl: 'ftp://exemple.fr/a.jpg', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must start with http:// or https://'

  Scenario: refuse un tag inconnu ou absent
    Given path 'trips'
    And request { title: 'Tag', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'friends' }
    When method post
    Then status 400
    And match response.detail == 'Unknown trip tag: friends'

    Given path 'trips'
    And request { title: 'Sans tag', startDate: '2027-03-12', endDate: '2027-03-15' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour un voyage inconnu
    Given path 'trips', unknownId
    And request { title: 'Fantôme', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }
    When method put
    Then status 404

    Given path 'trips', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'trips', 'pas-un-uuid'
    When method delete
    Then status 400
