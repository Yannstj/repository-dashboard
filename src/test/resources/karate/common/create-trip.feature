@ignore
Feature: Création d'un voyage, réutilisable par les autres scénarios

  Scenario:
    * def tripTitle = karate.get('tripTitle', 'Week-end à Lisbonne')
    * def tripImageUrl = karate.get('tripImageUrl', 'https://exemple.fr/lisbonne.jpg')
    * def tripStartDate = karate.get('tripStartDate', '2027-03-12')
    * def tripEndDate = karate.get('tripEndDate', '2027-03-15')
    * def tripTag = karate.get('tripTag', 'family')

    Given url baseUrl
    And path 'trips'
    And request { title: '#(tripTitle)', imageUrl: '#(tripImageUrl)', startDate: '#(tripStartDate)', endDate: '#(tripEndDate)', tag: '#(tripTag)' }
    When method post
    Then status 201
    * def tripId = response.id
