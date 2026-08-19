package zeliusdev.lambdaAttackPlus;

import zeliusdev.lambdaAttackPlus.versions.v1_21_9.ProtocolProvider1219;

public final class UniversalFactory {

  private UniversalFactory() {
  }

  public static UniversalProtocol authenticate(
      GameVersion gameVersion,
      String username) {

    if (gameVersion == GameVersion.VERSION_1_21_9) {
      return new ProtocolProvider1219().create(username);
    }

    throw new IllegalArgumentException(
        "Unsupported game version: " + gameVersion);
  }
}
