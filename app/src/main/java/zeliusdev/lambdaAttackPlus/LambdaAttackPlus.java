package zeliusdev.lambdaAttackPlus;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

import org.geysermc.mcprotocollib.network.ProxyInfo;

public class LambdaAttackPlus {
  public static final String PROJECT_NAME = "LambdaAttackPlus";
  private static final Logger LOGGER = Logger.getLogger(PROJECT_NAME);

  private static final LambdaAttackPlus instance = new LambdaAttackPlus();

  public static Logger getLogger() {
    return LOGGER;
  }

  public static LambdaAttackPlus getInstance() {
    return instance;
  }

  private boolean running = false;

  private List<ProxyInfo> proxies;

  private List<String> names;

  private ExecutorService threadPool = Executors.newCachedThreadPool();

  public void start(Options options) {
    running = true;
    for (int i = 0; i < options.amount; i++) {
      String username = String.format(options.botNameFormat, i);

      if (names != null) {
        if (names.size() <= i) {
          LOGGER.warning("Amount is higher than the name list size. Limitting amount size now...");
        }
        username = names.get(i);
      }

      UniversalProtocol account = authenticate(options.gameVersion, username, "");

      Bot bot;

      if (proxies != null) {
        ProxyInfo proxy = proxies.get(i % proxies.size());

      }
    }
  }

  public UniversalProtocol authenticate(GameVersion gameVersion, String username, String password) {
    UniversalProtocol protocol;
    if (!password.isEmpty()) {
      throw new UnsupportedOperationException("Not implemented");
      // protocol = new MinecraftProtocol(username, password);
      // LOGGER.info("Successfully authenticated user");
    } else {
      protocol = UniversalFactory.authenticate(gameVersion, username);
    }

    return protocol;
  }

}
