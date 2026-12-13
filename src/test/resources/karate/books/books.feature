@books
Feature: Livres

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée un livre lu puis le retrouve dans la liste
    * def createdBook = call read('classpath:karate/common/create-book.feature') { bookFinishedOn: '2026-12-12' }

    Given path 'books'
    When method get
    Then status 200
    And match response contains { id: '#(createdBook.bookId)', title: 'Things We Never Got Over', author: 'Lucy Score', coverUrl: 'https://exemple.fr/couverture.jpg', genre: 'Romance', rating: 4, finishedOn: '2026-12-12', review: 'Très bien' }

  Scenario: crée un livre pas encore lu avec des valeurs vides par défaut
    Given path 'books'
    And request { title: 'À lire' }
    When method post
    Then status 201
    * def bookId = response.id

    Given path 'books'
    When method get
    Then status 200
    And match response contains { id: '#(bookId)', title: 'À lire', author: '', coverUrl: '', genre: '', rating: 0, finishedOn: null, review: '' }

  Scenario: ajoute les nouveaux livres en fin de liste
    * def firstBook = call read('classpath:karate/common/create-book.feature') { bookTitle: 'Premier' }
    * def secondBook = call read('classpath:karate/common/create-book.feature') { bookTitle: 'Second' }

    Given path 'books'
    When method get
    Then status 200
    * def ownBooks = karate.jsonPath(response, "$[?(@.id=='" + firstBook.bookId + "' || @.id=='" + secondBook.bookId + "')]")
    And match ownBooks[*].title == ['Premier', 'Second']

  Scenario: modifie tous les champs sans changer la place
    * def firstBook = call read('classpath:karate/common/create-book.feature') { bookTitle: 'Avant' }
    * def secondBook = call read('classpath:karate/common/create-book.feature') { bookTitle: 'Après' }

    Given path 'books', firstBook.bookId
    And request { title: 'Modifié', author: 'Autre', coverUrl: '', genre: 'Thriller', rating: 5, finishedOn: '2026-03-01', review: 'Excellent' }
    When method put
    Then status 204

    Given path 'books'
    When method get
    Then status 200
    * def ownBooks = karate.jsonPath(response, "$[?(@.id=='" + firstBook.bookId + "' || @.id=='" + secondBook.bookId + "')]")
    And match ownBooks[0] == { id: '#(firstBook.bookId)', title: 'Modifié', author: 'Autre', coverUrl: '', genre: 'Thriller', rating: 5, finishedOn: '2026-03-01', review: 'Excellent' }
    And match ownBooks[1].id == secondBook.bookId

  Scenario: supprime un livre
    * def createdBook = call read('classpath:karate/common/create-book.feature')

    Given path 'books', createdBook.bookId
    When method delete
    Then status 204

    Given path 'books'
    When method get
    Then status 200
    And match response[*].id !contains createdBook.bookId

  Scenario Outline: accepte la note <rating>
    Given path 'books'
    And request { title: 'Livre', rating: <rating> }
    When method post
    Then status 201

    Examples:
      | rating |
      | 0      |
      | 3      |
      | 5      |

  Scenario Outline: refuse la note <rating>
    Given path 'books'
    And request { title: 'Livre', rating: <rating> }
    When method post
    Then status 400
    And match response.detail == 'Rating must be between 0 and 5'

    Examples:
      | rating |
      | -1     |
      | 6      |

  Scenario: refuse un titre vide ou de plus de 200 caractères
    * def tooLongTitle = 'x'.repeat(201)

    Given path 'books'
    And request { title: '   ' }
    When method post
    Then status 400

    Given path 'books'
    And request { title: '#(tooLongTitle)' }
    When method post
    Then status 400

  Scenario: refuse un auteur, un genre ou un avis trop longs
    * def tooLongAuthor = 'x'.repeat(101)
    * def tooLongGenre = 'x'.repeat(51)
    * def tooLongReview = 'x'.repeat(5001)

    Given path 'books'
    And request { title: 'Livre', author: '#(tooLongAuthor)' }
    When method post
    Then status 400
    And match response.detail == 'Author must not exceed 100 characters'

    Given path 'books'
    And request { title: 'Livre', genre: '#(tooLongGenre)' }
    When method post
    Then status 400
    And match response.detail == 'Genre must not exceed 50 characters'

    Given path 'books'
    And request { title: 'Livre', review: '#(tooLongReview)' }
    When method post
    Then status 400
    And match response.detail == 'Review must not exceed 5000 characters'

  Scenario: refuse une couverture qui n'est pas en http(s)
    Given path 'books'
    And request { title: 'Livre', coverUrl: 'ftp://exemple.fr/a.jpg' }
    When method post
    Then status 400
    And match response.detail == 'Image URL must start with http:// or https://'

  Scenario: refuse une requête sans titre ou une date mal formée
    Given path 'books'
    And request { author: 'Lucy Score' }
    When method post
    Then status 400

    Given path 'books'
    And request { title: 'Livre', finishedOn: 'hier' }
    When method post
    Then status 400

  Scenario: renvoie 404 pour un livre inconnu
    Given path 'books', unknownId
    And request { title: 'Livre' }
    When method put
    Then status 404

    Given path 'books', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'books', 'pas-un-uuid'
    When method delete
    Then status 400
