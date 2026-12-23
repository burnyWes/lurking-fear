package lurkingfear.game.domain;

public record RoundStatistics(
    RoundEnding ending,
    int zombiesKilled,
    Milliseconds duration,
    int shotsFired,
    int hits,
    int headshots) {}
