@master-todos
Feature: Master To Do List

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: creates an unchecked task then finds it in the list
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Appeler la banque' }

    Given path 'master-todos'
    When method get
    Then status 200
    And match response contains { id: '#(createdTodo.todoId)', label: 'Appeler la banque', done: false }

  Scenario: appends new tasks at the end of the list
    * def firstTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Première' }
    * def secondTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Seconde' }

    Given path 'master-todos'
    When method get
    Then status 200
    * def ownTodos = karate.jsonPath(response, "$[?(@.id=='" + firstTodo.todoId + "' || @.id=='" + secondTodo.todoId + "')]")
    And match ownTodos[*].label == ['Première', 'Seconde']

  Scenario: accepts a task with an empty label
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: '' }

    Given path 'master-todos'
    When method get
    Then status 200
    And match response contains { id: '#(createdTodo.todoId)', label: '', done: false }

  Scenario: updates the label and checks the task
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature')

    Given path 'master-todos', createdTodo.todoId
    And request { label: 'Appeler le notaire', done: true }
    When method put
    Then status 204

    Given path 'master-todos'
    When method get
    Then status 200
    And match response contains { id: '#(createdTodo.todoId)', label: 'Appeler le notaire', done: true }

  Scenario: keeps the task position after an update
    * def firstTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Première' }
    * def secondTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Seconde' }

    Given path 'master-todos', firstTodo.todoId
    And request { label: 'Première modifiée', done: true }
    When method put
    Then status 204

    Given path 'master-todos'
    When method get
    Then status 200
    * def ownTodos = karate.jsonPath(response, "$[?(@.id=='" + firstTodo.todoId + "' || @.id=='" + secondTodo.todoId + "')]")
    And match ownTodos[*].label == ['Première modifiée', 'Seconde']

  Scenario: reorders tasks to set priorities
    * def firstTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Première' }
    * def secondTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Seconde' }
    * def thirdTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Troisième' }

    Given path 'master-todos', 'order'
    And request { ids: ['#(thirdTodo.todoId)', '#(firstTodo.todoId)', '#(secondTodo.todoId)'] }
    When method put
    Then status 204

    Given path 'master-todos'
    When method get
    Then status 200
    * def ownTodos = karate.jsonPath(response, "$[?(@.id=='" + firstTodo.todoId + "' || @.id=='" + secondTodo.todoId + "' || @.id=='" + thirdTodo.todoId + "')]")
    And match ownTodos[*].label == ['Troisième', 'Première', 'Seconde']

  Scenario: reordering only some tasks leaves the others in place
    * def firstTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Première' }
    * def middleTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Au milieu' }
    * def lastTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Dernière' }

    Given path 'master-todos', 'order'
    And request { ids: ['#(lastTodo.todoId)', '#(firstTodo.todoId)'] }
    When method put
    Then status 204

    Given path 'master-todos'
    When method get
    Then status 200
    * def ownTodos = karate.jsonPath(response, "$[?(@.id=='" + firstTodo.todoId + "' || @.id=='" + middleTodo.todoId + "' || @.id=='" + lastTodo.todoId + "')]")
    And match ownTodos[*].label == ['Dernière', 'Au milieu', 'Première']

  Scenario: rejects a reorder with duplicates, a missing list or an unknown task
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature')

    Given path 'master-todos', 'order'
    And request { ids: ['#(createdTodo.todoId)', '#(createdTodo.todoId)'] }
    When method put
    Then status 400

    Given path 'master-todos', 'order'
    And request {}
    When method put
    Then status 400

    Given path 'master-todos', 'order'
    And request { ids: ['#(createdTodo.todoId)', '#(unknownId)'] }
    When method put
    Then status 404

  Scenario: deletes a task
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature')

    Given path 'master-todos', createdTodo.todoId
    When method delete
    Then status 204

    Given path 'master-todos'
    When method get
    Then status 200
    And match response[*].id !contains createdTodo.todoId

  Scenario: rejects a label longer than 200 characters
    * def tooLongLabel = 'x'.repeat(201)

    Given path 'master-todos'
    And request { label: '#(tooLongLabel)' }
    When method post
    Then status 400

  Scenario: rejects a request without label or checked state
    Given path 'master-todos'
    And request {}
    When method post
    Then status 400

    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature')
    Given path 'master-todos', createdTodo.todoId
    And request { label: 'Sans état' }
    When method put
    Then status 400

  Scenario: returns 404 for an unknown task
    Given path 'master-todos', unknownId
    And request { label: 'Fantôme', done: false }
    When method put
    Then status 404

    Given path 'master-todos', unknownId
    When method delete
    Then status 404

  Scenario: returns 400 for a malformed id
    Given path 'master-todos', 'pas-un-uuid'
    When method delete
    Then status 400
