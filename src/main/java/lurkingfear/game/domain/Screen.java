package lurkingfear.game.domain;

public sealed interface Screen
    permits SplashScreen,
        TitleScreen,
        MenuScreen,
        ResultScreen,
        RecordScreen,
        NoticeScreen,
        EmptyScreen {}
