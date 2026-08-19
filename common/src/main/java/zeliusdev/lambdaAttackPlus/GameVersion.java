package zeliusdev.lambdaAttackPlus;

public enum GameVersion {

  VERSION_1_21_11("1.21.11");

  private final String name;

  GameVersion(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  @Override
  public String toString() {
    return name;
  }
}
