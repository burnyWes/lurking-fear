package lurkingfear.game.domain;

public record RoundStatistics(
    RoundEnding ending,
    Kills kills,
    Milliseconds duration,
    int shotsFired,
    int hits,
    int headshots) {}
