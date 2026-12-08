function fn() {
  karate.configure('connectTimeout', 5000);
  karate.configure('readTimeout', 10000);

  return {
    baseUrl: karate.properties['app.baseUrl'],
    unknownHabitId: '00000000-0000-0000-0000-000000000000',

    // La base est partagée entre tous les scénarios : chacun fabrique ses propres données
    // (positions et années uniques) pour ne jamais dépendre de ce que les autres ont laissé
    uniquePosition: function () {
      return Math.floor(Math.random() * 2000000000) + 1;
    },
    uniqueYear: function () {
      return Math.floor(Math.random() * 6000) + 3000;
    }
  };
}
