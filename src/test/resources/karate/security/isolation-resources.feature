@security
Feature: Resources are private to each user

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: journal entries
    * def created = call read('classpath:karate/common/create-journal-entry.feature') { entryTitle: 'Secret' }
    * def entryId = created.entryId
    * configure headers = bob

    Given path 'journal-entries'
    When method get
    Then status 200
    And match response[*].id !contains entryId

    Given path 'journal-entries', entryId
    When method get
    Then status 404

    Given path 'journal-entries', entryId
    And request { title: 'Piraté', content: 'Piraté' }
    When method put
    Then status 404

    Given path 'journal-entries', entryId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'journal-entries', entryId
    When method get
    Then status 200
    And match response.title == 'Secret'

  Scenario: goals
    * def created = call read('classpath:karate/common/create-goal.feature') { goalTitle: 'Objectif secret' }
    * def goalId = created.goalId
    * configure headers = bob

    Given path 'goals'
    When method get
    Then status 200
    And match response[*].id !contains goalId

    Given path 'goals', goalId
    And request { horizon: 'long_term', emoji: '💥', title: 'Piraté', imageUrl: '', status: 'on_hold' }
    When method put
    Then status 404

    Given path 'goals', goalId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'goals'
    When method get
    Then status 200
    * def found = karate.filter(response, function(item) { return item.id == goalId })
    And match found[*].title == ['Objectif secret']

  Scenario: books
    * def created = call read('classpath:karate/common/create-book.feature') { bookTitle: 'Livre secret' }
    * def bookId = created.bookId
    * configure headers = bob

    Given path 'books'
    When method get
    Then status 200
    And match response[*].id !contains bookId

    Given path 'books', bookId
    And request { title: 'Piraté', author: 'Bob', coverUrl: '', genre: '', rating: 1, finishedOn: null, review: '' }
    When method put
    Then status 404

    Given path 'books', bookId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'books'
    When method get
    Then status 200
    * def found = karate.filter(response, function(item) { return item.id == bookId })
    And match found[*].title == ['Livre secret']

  Scenario: media
    * def created = call read('classpath:karate/common/create-media.feature') { mediaTitle: 'Film secret' }
    * def mediaId = created.mediaId
    * configure headers = bob

    Given path 'media'
    When method get
    Then status 200
    And match response[*].id !contains mediaId

    Given path 'media', mediaId
    And request { title: 'Piraté', posterUrl: '', genre: '', rating: 1, status: 'watchlist', watchedOn: null, review: '' }
    When method put
    Then status 404

    Given path 'media', mediaId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'media'
    When method get
    Then status 200
    * def found = karate.filter(response, function(item) { return item.id == mediaId })
    And match found[*].title == ['Film secret']

  Scenario: trips
    * def created = call read('classpath:karate/common/create-trip.feature') { tripTitle: 'Voyage secret' }
    * def tripId = created.tripId
    * configure headers = bob

    Given path 'trips'
    When method get
    Then status 200
    And match response[*].id !contains tripId

    Given path 'trips', tripId
    And request { title: 'Piraté', imageUrl: '', startDate: '2027-01-01', endDate: '2027-01-02', tag: 'work' }
    When method put
    Then status 404

    Given path 'trips', tripId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'trips'
    When method get
    Then status 200
    * def found = karate.filter(response, function(item) { return item.id == tripId })
    And match found[*].title == ['Voyage secret']

  Scenario: planner tasks
    * def weekStart = uniqueMonday()
    * def created = call read('classpath:karate/common/create-planner-task.feature') { weekStart: '#(weekStart)', taskLabel: 'Tâche secrète' }
    * def taskId = created.taskId
    * configure headers = bob

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks == []

    Given path 'planner', 'tasks', taskId
    And request { label: 'Piratée', done: true }
    When method put
    Then status 404

    Given path 'planner', 'tasks', taskId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.tasks[*].label == ['Tâche secrète']

  Scenario: recipes
    * def created = call read('classpath:karate/common/create-recipe.feature') { recipeTitle: 'Recette secrète' }
    * def recipeId = created.recipeId
    * configure headers = bob

    Given path 'recipes'
    When method get
    Then status 200
    And match response[*].id !contains recipeId

    Given path 'recipes', recipeId
    When method get
    Then status 404

    Given path 'recipes', recipeId
    And request { title: 'Piratée', mealType: 'dinner', imageUrl: '', ingredients: '', instructions: '' }
    When method put
    Then status 404

    Given path 'recipes', recipeId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'recipes'
    When method get
    Then status 200
    And match response[*].id contains recipeId

  Scenario: meal ideas
    * def created = call read('classpath:karate/common/create-meal-idea.feature') { mealName: 'Idée secrète' }
    * def mealIdeaId = created.mealIdeaId
    * configure headers = bob

    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response[*].id !contains mealIdeaId

    Given path 'meal-ideas', mealIdeaId
    And request { name: 'Piratée' }
    When method put
    Then status 404

    Given path 'meal-ideas', mealIdeaId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'meal-ideas'
    When method get
    Then status 200
    And match response[*].id contains mealIdeaId

  Scenario: grocery items
    * def created = call read('classpath:karate/common/create-grocery-item.feature') { groceryLabel: 'Course secrète' }
    * def groceryItemId = created.groceryItemId
    * configure headers = bob

    Given path 'grocery-items'
    When method get
    Then status 200
    And match response[*].id !contains groceryItemId

    Given path 'grocery-items', groceryItemId
    And request { label: 'Piratée', done: true }
    When method put
    Then status 404

    Given path 'grocery-items', groceryItemId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'grocery-items'
    When method get
    Then status 200
    And match response[*].id contains groceryItemId

  Scenario: reading list items
    * def created = call read('classpath:karate/common/create-reading-list-item.feature') { readingText: 'Lecture secrète' }
    * def readingItemId = created.readingItemId
    * configure headers = bob

    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response[*].id !contains readingItemId

    Given path 'reading-list-items', readingItemId
    And request { emoji: '💥', text: 'Piratée' }
    When method put
    Then status 404

    Given path 'reading-list-items', readingItemId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'reading-list-items'
    When method get
    Then status 200
    And match response[*].id contains readingItemId

  Scenario: vision board images
    * def created = call read('classpath:karate/common/create-vision-board-image.feature')
    * def visionImageId = created.visionImageId
    * configure headers = bob

    Given path 'vision-board-images'
    When method get
    Then status 200
    And match response[*].id !contains visionImageId

    Given path 'vision-board-images', visionImageId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'vision-board-images'
    When method get
    Then status 200
    And match response[*].id contains visionImageId

  Scenario: bucket list items
    * def created = call read('classpath:karate/common/create-bucket-list-item.feature') { itemLabel: 'Souhait secret' }
    * def itemId = created.itemId
    * configure headers = bob

    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response[*].id !contains itemId

    Given path 'bucket-list-items', itemId
    And request { label: 'Piraté', done: true }
    When method put
    Then status 404

    Given path 'bucket-list-items', itemId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'bucket-list-items'
    When method get
    Then status 200
    And match response[*].id contains itemId

  Scenario: packing items
    * def created = call read('classpath:karate/common/create-packing-item.feature') { itemLabel: 'Objet secret' }
    * def itemId = created.itemId
    * configure headers = bob

    Given path 'packing-items'
    When method get
    Then status 200
    And match response[*].id !contains itemId

    Given path 'packing-items', itemId
    And request { label: 'Piraté', notes: '', done: true }
    When method put
    Then status 404

    Given path 'packing-items', itemId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'packing-items'
    When method get
    Then status 200
    And match response[*].id contains itemId

  Scenario: master todos
    * def created = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Tâche secrète' }
    * def todoId = created.todoId
    * configure headers = bob

    Given path 'master-todos'
    When method get
    Then status 200
    And match response[*].id !contains todoId

    Given path 'master-todos', todoId
    And request { label: 'Piratée', done: true }
    When method put
    Then status 404

    Given path 'master-todos', 'order'
    And request { ids: ['#(todoId)'] }
    When method put
    Then status 404

    Given path 'master-todos', todoId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'master-todos'
    When method get
    Then status 200
    And match response[*].id contains todoId

  Scenario: calendar events
    * def eventDate = uniqueYear() + '-05-10'
    * def created = call read('classpath:karate/common/create-calendar-event.feature') { eventDate: '#(eventDate)', eventTitle: 'Événement secret' }
    * def eventId = created.eventId
    * configure headers = bob

    Given path 'calendar-events'
    And param month = eventDate.substring(0, 7)
    When method get
    Then status 200
    And match response[*].id !contains eventId

    Given path 'calendar-events', eventId
    And request { title: 'Piraté', status: 'done', comment: '' }
    When method put
    Then status 404

    Given path 'calendar-events', eventId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'calendar-events'
    And param month = eventDate.substring(0, 7)
    When method get
    Then status 200
    And match response[*].id contains eventId

  Scenario: calendar periods
    * def periodYear = uniqueYear()
    * def created = call read('classpath:karate/common/create-calendar-period.feature') { periodYear: '#(periodYear)', periodLabel: 'Période secrète' }
    * def periodId = created.periodId
    * configure headers = bob

    Given path 'calendar-periods'
    And param month = periodYear + '-07'
    When method get
    Then status 200
    And match response[*].id !contains periodId

    Given path 'calendar-periods', periodId
    And request { label: 'Piratée', color: 'blue', startDate: '#(periodYear + "-07-10")', endDate: '#(periodYear + "-07-24")' }
    When method put
    Then status 404

    Given path 'calendar-periods', periodId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'calendar-periods'
    And param month = periodYear + '-07'
    When method get
    Then status 200
    And match response[*].id contains periodId

  Scenario: planner highlights
    * def weekStart = uniqueMonday()
    * def created = call read('classpath:karate/common/create-planner-highlight.feature') { weekStart: '#(weekStart)', highlightText: 'Priorité secrète' }
    * def highlightId = created.highlightId
    * configure headers = bob

    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.highlights[*].id !contains highlightId

    Given path 'planner', 'highlights', highlightId
    And request { emoji: '💥', text: 'Piratée' }
    When method put
    Then status 404

    Given path 'planner', 'highlights', highlightId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'planner', 'weeks', weekStart
    When method get
    Then status 200
    And match response.highlights[*].id contains highlightId

  Scenario: priority habits
    * def created = call read('classpath:karate/common/create-priority-habit.feature') { priorityText: 'Priorité secrète' }
    * def priorityId = created.priorityId
    * configure headers = bob

    Given path 'priority-habits'
    When method get
    Then status 200
    And match response[*].id !contains priorityId

    Given path 'priority-habits', priorityId
    And request { emoji: '💥', text: 'Piratée' }
    When method put
    Then status 404

    Given path 'priority-habits', priorityId
    When method delete
    Then status 404

    * configure headers = alice
    Given path 'priority-habits'
    When method get
    Then status 200
    And match response[*].id contains priorityId

  Scenario: images
    * def uploaded = call read('classpath:karate/common/upload-image.feature') { imageKind: 'banner' }
    * def imageId = uploaded.uploadedImageId
    * configure headers = bob

    Given path 'images'
    When method get
    Then status 200
    And match response[*].id !contains imageId

    Given path 'images', imageId
    When method get
    Then status 404

    # Resetting or replacing the banner of Bob leaves the one of Alice untouched
    Given path 'images'
    And param kind = 'banner'
    When method delete
    Then status 204

    * call read('classpath:karate/common/upload-image.feature') { imageKind: 'banner', imageFile: 'pixel.jpg', imageContentType: 'image/jpeg' }

    * configure headers = alice
    Given path 'images', imageId
    When method get
    Then status 200
    And match header Content-Type == 'image/png'
