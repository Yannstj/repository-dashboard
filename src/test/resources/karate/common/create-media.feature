@ignore
Feature: Création d'une série ou d'un film, réutilisable par les autres scénarios

  Scenario:
    * def mediaKind = karate.get('mediaKind', 'tv')
    * def mediaTitle = karate.get('mediaTitle', 'Ted Lasso')
    * def mediaPosterUrl = karate.get('mediaPosterUrl', 'https://exemple.fr/affiche.jpg')
    * def mediaGenre = karate.get('mediaGenre', 'Comedy')
    * def mediaRating = karate.get('mediaRating', 8)
    * def mediaStatus = karate.get('mediaStatus', 'watched')
    * def mediaWatchedOn = karate.get('mediaWatchedOn', null)
    * def mediaReview = karate.get('mediaReview', 'Super')

    Given url baseUrl
    And path 'media'
    And request { kind: '#(mediaKind)', title: '#(mediaTitle)', posterUrl: '#(mediaPosterUrl)', genre: '#(mediaGenre)', rating: '#(mediaRating)', status: '#(mediaStatus)', watchedOn: '#(mediaWatchedOn)', review: '#(mediaReview)' }
    When method post
    Then status 201
    * def mediaId = response.id
