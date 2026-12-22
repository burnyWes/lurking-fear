package lurkingfear.game.domain;

public record RoundStatistics(
    int zombiesKilled, Milliseconds duration, int shotsFired, int hits, int headshots) {}
