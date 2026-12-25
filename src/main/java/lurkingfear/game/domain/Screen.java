package lurkingfear.game.domain;

public sealed interface Screen
    permits TitleScreen, MenuScreen, ResultScreen, RecordScreen, NoticeScreen, EmptyScreen {}
