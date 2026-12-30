package lurkingfear.game.domain;

public sealed interface Screen
    permits SplashScreen,
        TitleScreen,
        MenuScreen,
        RecordScreen,
        NoticeScreen,
        BriefingScreen,
        RoundScreen,
        MapScreen,
        SafeView {}
