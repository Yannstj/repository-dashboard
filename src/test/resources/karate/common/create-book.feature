@ignore
Feature: Création d'un livre, réutilisable par les autres scénarios

  Scenario:
    * def bookTitle = karate.get('bookTitle', 'Things We Never Got Over')
    * def bookAuthor = karate.get('bookAuthor', 'Lucy Score')
    * def bookCoverUrl = karate.get('bookCoverUrl', 'https://exemple.fr/couverture.jpg')
    * def bookGenre = karate.get('bookGenre', 'Romance')
    * def bookRating = karate.get('bookRating', 4)
    * def bookFinishedOn = karate.get('bookFinishedOn', null)
    * def bookReview = karate.get('bookReview', 'Très bien')

    Given url baseUrl
    And path 'books'
    And request { title: '#(bookTitle)', author: '#(bookAuthor)', coverUrl: '#(bookCoverUrl)', genre: '#(bookGenre)', rating: '#(bookRating)', finishedOn: '#(bookFinishedOn)', review: '#(bookReview)' }
    When method post
    Then status 201
    * def bookId = response.id
