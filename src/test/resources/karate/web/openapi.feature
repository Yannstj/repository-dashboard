@web
Feature: API documentation

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl
    * configure headers = null

  # No token: the documentation is public
  Scenario: exposes all routes in the OpenAPI specification
    Given path 'v3', 'api-docs'
    When method get
    Then status 200
    And match response.openapi == '#string'
    And match karate.keysOf(response.paths) contains only
      """
      [
        '/habits',
        '/images',
        '/images/{imageId}',
        '/habits/{habitId}',
        '/habits/entries',
        '/habits/{habitId}/name',
        '/habits/{habitId}/archive',
        '/habits/{habitId}/entries/{date}',
        '/check-ins/{date}',
        '/calendar-events',
        '/calendar-events/{eventId}',
        '/calendar-periods',
        '/calendar-periods/{periodId}',
        '/master-todos',
        '/master-todos/order',
        '/master-todos/{todoId}',
        '/planner/weeks/{weekStart}',
        '/planner/tasks',
        '/planner/tasks/{taskId}',
        '/planner/highlights',
        '/planner/highlights/{highlightId}',
        '/journal-entries',
        '/journal-entries/{entryId}',
        '/priority-habits',
        '/priority-habits/{habitId}',
        '/note-to-self',
        '/goals',
        '/goals/{goalId}',
        '/vision-board-images',
        '/vision-board-images/{imageId}',
        '/workout-routine',
        '/workout-routine/{day}',
        '/meal-ideas',
        '/meal-ideas/{mealIdeaId}',
        '/grocery-items',
        '/grocery-items/{itemId}',
        '/recipes',
        '/recipes/{recipeId}',
        '/books',
        '/books/{bookId}',
        '/reading-list-items',
        '/reading-list-items/{itemId}',
        '/media',
        '/media/{mediaId}',
        '/trips',
        '/trips/{tripId}',
        '/bucket-list-items',
        '/bucket-list-items/{itemId}',
        '/packing-items',
        '/packing-items/{itemId}',
        '/stats/habits',
        '/stats/books',
        '/stats/media',
        '/stats/planner'
      ]
      """

  Scenario: serves the Swagger UI
    Given path 'swagger-ui.html'
    When method get
    Then status 200
