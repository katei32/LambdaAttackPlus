package zeliusdev.lambdaAttackPlus;

public final class UniversalFactory {

  private UniversalFactory() {
  }

  public static UniversalProtocol authenticate(
      GameVersion gameVersion,
      String username) {

    ProtocolProvider provider = VersionLoader.load(gameVersion);

    return provider.create(username);
  }
}
