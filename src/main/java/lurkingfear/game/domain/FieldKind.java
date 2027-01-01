package lurkingfear.game.domain;

public enum FieldKind {
  HINT,
  SILENT,
  PINGING,
  TRIGGER;

  public boolean belongsToTheChain() {
    return this == SILENT || this == PINGING;
  }
}
