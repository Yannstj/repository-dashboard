@trips
Feature: Travel Plans - trips

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates a trip then finds it in the list
    * def createdTrip = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Lisbonne', tripStartDate: '2027-03-12', tripEndDate: '2027-03-15', tripTag: 'family' }

    Given path 'trips'
    When method get
    Then status 200
    And match response contains { id: '#(createdTrip.tripId)', title: 'Lisbonne', imageUrl: 'https://exemple.fr/lisbonne.jpg', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }

  Scenario: sorts trips by start date then by title
    * def laterTrip = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Tri B', tripStartDate: '2031-06-01', tripEndDate: '2031-06-05' }
    * def sameDayTripB = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Tri Beta', tripStartDate: '2030-01-10', tripEndDate: '2030-01-12' }
    * def sameDayTripA = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Tri Alpha', tripStartDate: '2030-01-10', tripEndDate: '2030-01-12' }

    Given path 'trips'
    When method get
    Then status 200
    * def ownTrips = karate.jsonPath(response, "$[?(@.id=='" + laterTrip.tripId + "' || @.id=='" + sameDayTripB.tripId + "' || @.id=='" + sameDayTripA.tripId + "')]")
    And match ownTrips[*].title == ['Tri Alpha', 'Tri Beta', 'Tri B']

  Scenario: accepts a one-day trip without image
    * def createdTrip = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Escapade', tripImageUrl: '', tripStartDate: '2027-05-01', tripEndDate: '2027-05-01', tripTag: 'work' }

    Given path 'trips'
    When method get
    Then status 200
    And match response contains { id: '#(createdTrip.tripId)', title: 'Escapade', imageUrl: '', startDate: '2027-05-01', endDate: '2027-05-01', tag: 'work' }

  Scenario: creates a trip with no image in the request
    Given path 'trips'
    And request { title: 'Sans image', startDate: '2027-05-01', endDate: '2027-05-02', tag: 'work' }
    When method post
    Then status 201
    * def createdTripId = response.id

    Given path 'trips'
    When method get
    Then status 200
    And match response contains { id: '#(createdTripId)', title: 'Sans image', imageUrl: '', startDate: '2027-05-01', endDate: '2027-05-02', tag: 'work' }

  Scenario: replaces all fields of a trip
    * def createdTrip = call read('classpath:karate/common/create-trip.feature')

    Given path 'trips', createdTrip.tripId
    And request { title: 'Tokyo', imageUrl: 'https://exemple.fr/tokyo.jpg', startDate: '2027-10-01', endDate: '2027-10-14', tag: 'work' }
    When method put
    Then status 204

    Given path 'trips'
    When method get
    Then status 200
    And match response contains { id: '#(createdTrip.tripId)', title: 'Tokyo', imageUrl: 'https://exemple.fr/tokyo.jpg', startDate: '2027-10-01', endDate: '2027-10-14', tag: 'work' }

  Scenario: deletes a trip
    * def createdTrip = call read('classpath:karate/common/create-trip.feature')

    Given path 'trips', createdTrip.tripId
    When method delete
    Then status 204

    Given path 'trips'
    When method get
    Then status 200
    And match response[*].id !contains createdTrip.tripId

  Scenario: rejects an empty title or one longer than 100 characters
    * def tooLongTitle = 'x'.repeat(101)

    Given path 'trips'
    And request { title: '  ', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }
    When method post
    Then status 400

    Given path 'trips'
    And request { title: '#(tooLongTitle)', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }
    When method post
    Then status 400

  Scenario: rejects an end date before the start date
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

  Scenario: rejects missing or malformed dates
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

  Scenario: rejects an image that is not http(s)
    Given path 'trips'
    And request { title: 'Image', imageUrl: 'ftp://exemple.fr/a.jpg', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must start with http:// or https://'

  Scenario: rejects an unknown or missing tag
    Given path 'trips'
    And request { title: 'Tag', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'friends' }
    When method post
    Then status 400
    And match response.detail == 'Unknown trip tag: friends'

    Given path 'trips'
    And request { title: 'Sans tag', startDate: '2027-03-12', endDate: '2027-03-15' }
    When method post
    Then status 400

  Scenario: returns 404 for an unknown trip
    Given path 'trips', unknownId
    And request { title: 'Fantôme', startDate: '2027-03-12', endDate: '2027-03-15', tag: 'family' }
    When method put
    Then status 404

    Given path 'trips', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'trips', 'pas-un-uuid'
    When method delete
    Then status 400
