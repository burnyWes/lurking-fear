package lurkingfear.game.domain;

public enum FieldKind {
  HINT,
  SILENT,
  PINGING;

  public boolean belongsToTheChain() {
    return this != HINT;
  }
}
