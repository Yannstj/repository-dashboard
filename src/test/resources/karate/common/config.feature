@ignore
Feature: Shared configuration, called by the Background of each feature

  Scenario:
    * configure connectTimeout = 5000
    * configure readTimeout = 10000

    * def baseUrl = karate.properties['app.baseUrl']
    # One token per user for the whole run. `alice` and `bob` are header sets: `configure headers = bob` switches user
    * def tokens = karate.callSingle('classpath:karate/common/tokens.feature')
    * def aliceToken = tokens.aliceToken
    * def bobToken = tokens.bobToken
    * def alice = { Authorization: '#("Bearer " + aliceToken)' }
    * def bob = { Authorization: '#("Bearer " + bobToken)' }
    # Every feature runs as alice by default
    * configure headers = alice
    * def unknownId = '00000000-0000-0000-0000-000000000000'

    # The database is shared by all scenarios: each one builds its own data
    # (unique positions and years) to never depend on what the others left behind
    * def uniquePosition = function() { return Math.floor(Math.random() * 2000000000) + 1 }
    * def uniqueYear = function() { return Math.floor(Math.random() * 6000) + 3000 }
    # A Monday of a unique year: the Planner week is isolated from the other scenarios
    * def uniqueMonday = function() { return Java.type('java.time.LocalDate').of(Math.floor(Math.random() * 6000) + 3000, 1, 1).with(Java.type('java.time.temporal.TemporalAdjusters').nextOrSame(Java.type('java.time.DayOfWeek').MONDAY)).toString() }
    # Day relative to today in the application time zone (app.timezone), formatted yyyy-MM-dd
    * def localDay = function(daysAgo) { return Java.type('java.time.LocalDate').now(Java.type('java.time.ZoneId').of('Europe/Paris')).minusDays(daysAgo).toString() }
    # Monday of the current week, minus a number of weeks
    * def localMonday = function(weeksAgo) { return Java.type('java.time.LocalDate').now(Java.type('java.time.ZoneId').of('Europe/Paris')).with(Java.type('java.time.temporal.TemporalAdjusters').previousOrSame(Java.type('java.time.DayOfWeek').MONDAY)).minusWeeks(weeksAgo).toString() }
