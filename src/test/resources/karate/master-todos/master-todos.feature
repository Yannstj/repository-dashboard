@master-todos
Feature: Master To Do List

  Background:
    * call read('classpath:karate/common/config.feature')
    * url baseUrl

  Scenario: crée une tâche non cochée puis la retrouve dans la liste
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Appeler la banque' }

    Given path 'master-todos'
    When method get
    Then status 200
    And match response contains { id: '#(createdTodo.todoId)', label: 'Appeler la banque', done: false }

  Scenario: ajoute les nouvelles tâches en fin de liste
    * def firstTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Première' }
    * def secondTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: 'Seconde' }

    Given path 'master-todos'
    When method get
    Then status 200
    * def ownTodos = karate.jsonPath(response, "$[?(@.id=='" + firstTodo.todoId + "' || @.id=='" + secondTodo.todoId + "')]")
    And match ownTodos[*].label == ['Première', 'Seconde']

  Scenario: accepte une tâche au libellé vide
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature') { todoLabel: '' }

    Given path 'master-todos'
    When method get
    Then status 200
    And match response contains { id: '#(createdTodo.todoId)', label: '', done: false }

  Scenario: modifie le libellé et coche la tâche
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature')

    Given path 'master-todos', createdTodo.todoId
    And request { label: 'Appeler le notaire', done: true }
    When method put
    Then status 204

    Given path 'master-todos'
    When method get
    Then status 200
    And match response contains { id: '#(createdTodo.todoId)', label: 'Appeler le notaire', done: true }

  Scenario: garde la place de la tâche après modification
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

  Scenario: supprime une tâche
    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature')

    Given path 'master-todos', createdTodo.todoId
    When method delete
    Then status 204

    Given path 'master-todos'
    When method get
    Then status 200
    And match response[*].id !contains createdTodo.todoId

  Scenario: refuse un libellé de plus de 200 caractères
    * def tooLongLabel = 'x'.repeat(201)

    Given path 'master-todos'
    And request { label: '#(tooLongLabel)' }
    When method post
    Then status 400

  Scenario: refuse une requête sans libellé ou sans état coché
    Given path 'master-todos'
    And request {}
    When method post
    Then status 400

    * def createdTodo = call read('classpath:karate/common/create-master-todo.feature')
    Given path 'master-todos', createdTodo.todoId
    And request { label: 'Sans état' }
    When method put
    Then status 400

  Scenario: renvoie 404 pour une tâche inconnue
    Given path 'master-todos', unknownId
    And request { label: 'Fantôme', done: false }
    When method put
    Then status 404

    Given path 'master-todos', unknownId
    When method delete
    Then status 404

  Scenario: renvoie 400 pour un identifiant mal formé
    Given path 'master-todos', 'pas-un-uuid'
    When method delete
    Then status 400
