package zeliusdev.lambdaAttackPlus;

import java.util.HashMap;
import java.util.Map;
import java.util.ServiceLoader;

public class UniversalFactory {

  private static final Map<GameVersion, ProtocolProvider> PROVIDERS = loadProviders();

  private static Map<GameVersion, ProtocolProvider> loadProviders() {

    Map<GameVersion, ProtocolProvider> providers = new HashMap<>();

    for (ProtocolProvider provider : ServiceLoader.load(ProtocolProvider.class)) {

      providers.put(
          provider.getGameVersion(),
          provider);
    }

    return providers;
  }

  public static UniversalProtocol authenticate(
      GameVersion gameVersion,
      String username) {

    ProtocolProvider provider = PROVIDERS.get(gameVersion);

    if (provider == null) {
      throw new IllegalArgumentException(
          "Unsupported game version: " + gameVersion);
    }

    return provider.create(username);
  }
}
