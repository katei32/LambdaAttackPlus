package zeliusdev.lambdaAttackPlus;

public enum GameVersion {
  VERSION_1_21_4("1.21.4"),
  VERSION_1_21_5("1.21.5"),
  VERSION_1_21_6("1.21.6"),
  VERSION_1_21_7("1.21.7"),
  VERSION_1_21_11("1.21.11"),
  VERSION_1_21_9("1.21.9"),
  VERSION_26_1("26.1"),
  VERSION_26_2("26.2"),
  VERSION_26_3("26.3"),
  VERSION_26_4("26.4");

  private final String version;

  GameVersion(String version) {
    this.version = version;
  }

  public static GameVersion findByName(String name) {
    for (GameVersion version : values()) {
      if (version.version.equals(name)) {
        return version;
      }
    }

    return null;
  }

  public String getVersion() {
    return version;
  }
}
