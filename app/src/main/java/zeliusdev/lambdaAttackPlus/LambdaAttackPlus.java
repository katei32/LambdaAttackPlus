package zeliusdev.lambdaAttackPlus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LambdaAttackPlus {

  private static final Logger LOGGER = LambdaLogger.getLogger();

  private static final LambdaAttackPlus instance = new LambdaAttackPlus();

  public static Logger getLogger() {
    return LOGGER;
  }

  public static String getProjectName() {
    return LambdaLogger.PROJECT_NAME;
  }

  public static LambdaAttackPlus getInstance() {
    return instance;
  }

  private boolean running = false;

  private List<ProxySettings> proxies;

  private List<String> names;
  private final List<Bot> clients = new ArrayList<>();
  private final ExecutorService threadPool = Executors.newFixedThreadPool(2);

  public void start(Options options) {
    running = true;

    LOGGER.info("Starting bots...");

    for (int i = 0; i < options.amount; i++) {

      String username = String.format(options.botNameFormat, i);

      if (names != null) {
        if (i >= names.size()) {
          LOGGER.warning(
              "Amount is higher than the name list size. Limiting amount size now...");
          break;
        }

        username = names.get(i);
      }

      LOGGER.log(
          java.util.logging.Level.INFO,
          "Creating bot {0}",
          username);

      UniversalProtocol account = authenticate(
          options.gameVersion,
          username,
          "");

      LOGGER.log(
          java.util.logging.Level.INFO,
          "Protocol created for {0}: {1}",
          new Object[] {
              username,
              account.getClass().getName()
          });

      if (proxies != null && !proxies.isEmpty()) {
        ProxySettings proxy = proxies.get(i % proxies.size());

        account.setProxy(proxy);

        LOGGER.log(
            java.util.logging.Level.INFO,
            "Proxy assigned to {0}: {1}:{2}",
            new Object[] {
                username,
                proxy.getHost(),
                proxy.getPort()
            });
      }

      Bot bot = new Bot(options, account);

      clients.add(bot);

      LOGGER.log(
          java.util.logging.Level.INFO,
          "Bot {0} created",
          username);
    }

    LOGGER.info("All bots created. Starting connections...");

    for (Bot client : clients) {

      if (!running) {
        break;
      }

      try {
        TimeUnit.MILLISECONDS.sleep(options.joinDelayMs);
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        return;
      }

      LOGGER.log(
          java.util.logging.Level.INFO,
          "Calling connect() for {0}",
          client.getGameProfile().getName());

      client.connect(
          options.hostname,
          options.port);
    }

    LOGGER.info("Start finished");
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

  public void setProxies(List<ProxySettings> proxies) {
    this.proxies = proxies;

  }

  public void setNames(List<String> names) {
    this.names = names;
  }

  public void stop() {
    running = false;

    LOGGER.info("Stopping bots...");

    for (Bot bot : clients) {
      try {
        LOGGER.log(
            Level.INFO,
            "Stopping bot {0}",
            bot.getGameProfile().getName());

        bot.disconnect();

      } catch (Exception ex) {
        LOGGER.log(
            Level.WARNING,
            "Failed to stop " + bot.getGameProfile().getName(),
            ex);
      }
    }

    clients.clear();

    LOGGER.info("All bots stopped.");
  }

  public ExecutorService getThreadPool() {
    return threadPool;
  }

}
