@ignore
Feature: Configuration commune, appelée par le Background de chaque feature

  Scenario:
    * configure connectTimeout = 5000
    * configure readTimeout = 10000

    * def baseUrl = karate.properties['app.baseUrl']
    * def unknownId = '00000000-0000-0000-0000-000000000000'

    # La base est partagée entre tous les scénarios : chacun fabrique ses propres données
    # (positions et années uniques) pour ne jamais dépendre de ce que les autres ont laissé
    * def uniquePosition = function() { return Math.floor(Math.random() * 2000000000) + 1 }
    * def uniqueYear = function() { return Math.floor(Math.random() * 6000) + 3000 }
    # Un lundi d'une année unique : la semaine du Planner est isolée des autres scénarios
    * def uniqueMonday = function() { return Java.type('java.time.LocalDate').of(Math.floor(Math.random() * 6000) + 3000, 1, 1).with(Java.type('java.time.temporal.TemporalAdjusters').nextOrSame(Java.type('java.time.DayOfWeek').MONDAY)).toString() }
