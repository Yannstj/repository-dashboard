@ignore
Feature: Shared configuration, called by the Background of each feature

  Scenario:
    * configure connectTimeout = 5000
    * configure readTimeout = 10000

    * def baseUrl = karate.properties['app.baseUrl']
    * def unknownId = '00000000-0000-0000-0000-000000000000'

    # The database is shared by all scenarios: each one builds its own data
    # (unique positions and years) to never depend on what the others left behind
    * def uniquePosition = function() { return Math.floor(Math.random() * 2000000000) + 1 }
    * def uniqueYear = function() { return Math.floor(Math.random() * 6000) + 3000 }
    # A Monday of a unique year: the Planner week is isolated from the other scenarios
    * def uniqueMonday = function() { return Java.type('java.time.LocalDate').of(Math.floor(Math.random() * 6000) + 3000, 1, 1).with(Java.type('java.time.temporal.TemporalAdjusters').nextOrSame(Java.type('java.time.DayOfWeek').MONDAY)).toString() }
