@media
Feature: Séries et films

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée un titre vu puis le retrouve dans la liste
    * def createdMedia = call read('classpath:karate/common/create-media.feature') { mediaKind: 'movie', mediaTitle: 'Barbie', mediaGenre: 'Comedy', mediaRating: 7, mediaWatchedOn: '2026-12-12' }

    Given path 'media'
    When method get
    Then status 200
    And match response contains { id: '#(createdMedia.mediaId)', kind: 'movie', title: 'Barbie', posterUrl: 'https://exemple.fr/affiche.jpg', genre: 'Comedy', rating: 7, status: 'watched', watchedOn: '2026-12-12', review: 'Super' }

  Scenario: crée un titre à voir avec des valeurs vides par défaut
    Given path 'media'
    And request { kind: 'tv', title: 'À voir' }
    When method post
    Then status 201
    * def mediaId = response.id

    Given path 'media'
    When method get
    Then status 200
    And match response contains { id: '#(mediaId)', kind: 'tv', title: 'À voir', posterUrl: '', genre: '', rating: 0, status: 'watchlist', watchedOn: null, review: '' }

  Scenario Outline: accepte le statut <status>
    Given path 'media'
    And request { kind: 'tv', title: 'Titre', status: '<status>' }
    When method post
    Then status 201

    Examples:
      | status    |
      | watchlist |
      | up_next   |
      | watching  |
      | watched   |

  Scenario: ajoute les nouveaux titres en fin de liste
    * def firstMedia = call read('classpath:karate/common/create-media.feature') { mediaTitle: 'Premier' }
    * def secondMedia = call read('classpath:karate/common/create-media.feature') { mediaTitle: 'Second' }

    Given path 'media'
    When method get
    Then status 200
    * def ownMedia = karate.jsonPath(response, "$[?(@.id=='" + firstMedia.mediaId + "' || @.id=='" + secondMedia.mediaId + "')]")
    And match ownMedia[*].title == ['Premier', 'Second']

  Scenario: modifie tous les champs sauf le type, sans changer la place
    * def firstMedia = call read('classpath:karate/common/create-media.feature') { mediaKind: 'movie', mediaTitle: 'Avant', mediaStatus: 'watchlist' }
    * def secondMedia = call read('classpath:karate/common/create-media.feature') { mediaTitle: 'Après' }

    Given path 'media', firstMedia.mediaId
    And request { title: 'Modifié', posterUrl: '', genre: 'Drama', rating: 9, status: 'watched', watchedOn: '2026-03-01', review: 'Excellent' }
    When method put
    Then status 204

    Given path 'media'
    When method get
    Then status 200
    * def ownMedia = karate.jsonPath(response, "$[?(@.id=='" + firstMedia.mediaId + "' || @.id=='" + secondMedia.mediaId + "')]")
    And match ownMedia[0] == { id: '#(firstMedia.mediaId)', kind: 'movie', title: 'Modifié', posterUrl: '', genre: 'Drama', rating: 9, status: 'watched', watchedOn: '2026-03-01', review: 'Excellent' }
    And match ownMedia[1].id == secondMedia.mediaId

  Scenario: supprime un titre
    * def createdMedia = call read('classpath:karate/common/create-media.feature')

    Given path 'media', createdMedia.mediaId
    When method delete
    Then status 204

    Given path 'media'
    When method get
    Then status 200
    And match response[*].id !contains createdMedia.mediaId

  Scenario Outline: accepte la note <rating> (en demi-étoiles)
    Given path 'media'
    And request { kind: 'movie', title: 'Film', rating: <rating> }
    When method post
    Then status 201

    Examples:
      | rating |
      | 0      |
      | 5      |
      | 10     |

  Scenario Outline: refuse la note <rating>
    Given path 'media'
    And request { kind: 'movie', title: 'Film', rating: <rating> }
    When method post
    Then status 400
    And match response.detail == 'Rating must be between 0 and 10'

    Examples:
      | rating |
      | -1     |
      | 11     |

  Scenario: refuse un titre vide ou de plus de 200 caractères
    * def tooLongTitle = 'x'.repeat(201)

    Given path 'media'
    And request { kind: 'tv', title: '   ' }
    When method post
    Then status 400

    Given path 'media'
    And request { kind: 'tv', title: '#(tooLongTitle)' }
    When method post
    Then status 400

  Scenario: refuse un genre ou une critique trop longs
    * def tooLongGenre = 'x'.repeat(51)
    * def tooLongReview = 'x'.repeat(5001)

    Given path 'media'
    And request { kind: 'tv', title: 'Titre', genre: '#(tooLongGenre)' }
    When method post
    Then status 400
    And match response.detail == 'Genre must not exceed 50 characters'

    Given path 'media'
    And request { kind: 'tv', title: 'Titre', review: '#(tooLongReview)' }
    When method post
    Then status 400
    And match response.detail == 'Review must not exceed 5000 characters'

  Scenario: refuse une affiche qui n'est pas en http(s)
    Given path 'media'
    And request { kind: 'tv', title: 'Titre', posterUrl: 'ftp://exemple.fr/a.jpg' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must start with http:// or https://'

  Scenario: refuse un type ou un statut inconnu
    Given path 'media'
    And request { kind: 'anime', title: 'Titre' }
    When method post
    Then status 400
    And match response.detail == 'Unknown media kind: anime'

    Given path 'media'
    And request { kind: 'tv', title: 'Titre', status: 'dropped' }
    When method post
    Then status 400
    And match response.detail == 'Unknown watch status: dropped'

  Scenario: refuse une requête sans type, sans titre ou avec une date mal formée
    Given path 'media'
    And request { title: 'Titre' }
    When method post
    Then status 400

    Given path 'media'
    And request { kind: 'tv' }
    When method post
    Then status 400

    Given path 'media'
    And request { kind: 'tv', title: 'Titre', watchedOn: 'hier' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour un titre inconnu
    Given path 'media', unknownId
    And request { title: 'Titre' }
    When method put
    Then status 404

    Given path 'media', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'media', 'pas-un-uuid'
    When method delete
    Then status 400
