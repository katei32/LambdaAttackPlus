package zeliusdev.lambdaAttackPlus;

import java.util.ArrayList;
import java.util.Collections;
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

  private volatile boolean running = false;

  private volatile List<ProxySettings> proxies;

  private volatile List<String> names;
  private final List<Bot> clients = new ArrayList<>();
  private final ExecutorService threadPool = Executors.newFixedThreadPool(2);

  public void start(Options options) {
    if (options == null) {
      throw new IllegalArgumentException("Options are required");
    }
    synchronized (this) {
      if (running) {
        LOGGER.warning("A run is already active");
        return;
      }
      clients.removeIf(Bot::isTerminated);
      running = true;
    }

    try {
      startRun(options);
    } catch (RuntimeException ex) {
      running = false;
      throw ex;
    }
  }

  private void startRun(Options options) {

    LOGGER.info("Starting bots...");
    LOGGER.log(
        Level.INFO,
        "Target {0}:{1}, protocol {2}, automatic authentication {3}, bots per proxy {4}",
        new Object[] {
            options.hostname,
            options.port,
            options.gameVersion.getVersion(),
            options.autoRegister ? "enabled" : "disabled",
            options.botsPerProxy
        });
    List<String> loadedNames = names;
    List<String> usernames = new ArrayList<>();
    if (loadedNames == null) {
      for (int i = 0; i < options.amount; i++) {
        usernames.add(String.format(options.botNameFormat, i));
      }
    } else {
      usernames.addAll(loadedNames);
      if (loadedNames.size() < options.amount) {
        LOGGER.warning("Amount is higher than the name list size; using all loaded names");
      }
    }
    if (options.shuffleAccounts) {
      Collections.shuffle(usernames);
    }
    if (usernames.size() > options.amount) {
      usernames = new ArrayList<>(usernames.subList(0, options.amount));
    }

    List<ProxySettings> loadedProxies = proxies;
    if (loadedProxies != null && options.shuffleProxies) {
      loadedProxies = new ArrayList<>(loadedProxies);
      Collections.shuffle(loadedProxies);
    }

    for (int i = 0; i < usernames.size(); i++) {
      if (!running) {
        break;
      }

      String username = usernames.get(i);

      LOGGER.log(
          java.util.logging.Level.INFO,
          "Creating bot {0}",
          username);

      UniversalProtocol account;
      try {
        account = authenticate(options.gameVersion, username, "");
      } catch (RuntimeException | LinkageError ex) {
        LOGGER.log(Level.WARNING, "Could not create bot " + username, ex);
        continue;
      }

      if (loadedProxies != null && !loadedProxies.isEmpty()) {
        int proxyIndex = (i / options.botsPerProxy) % loadedProxies.size();
        ProxySettings proxy = loadedProxies.get(proxyIndex);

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

      synchronized (this) {
        if (!running) {
          bot.disconnect();
          break;
        }
        clients.add(bot);
      }

      LOGGER.log(
          java.util.logging.Level.INFO,
          "Bot {0} created",
          username);
    }

    LOGGER.info("All bots created. Starting connections...");

    List<Bot> runClients;
    synchronized (this) {
      runClients = List.copyOf(clients);
    }
    for (Bot client : runClients) {

      if (!running) {
        break;
      }

      try {
        TimeUnit.MILLISECONDS.sleep(options.joinDelayMs);
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        return;
      }

      if (!running) {
        break;
      }

      LOGGER.log(
          java.util.logging.Level.INFO,
          "Calling connect() for {0}",
          client.getGameProfile().getName());

      try {
        client.connect(options.hostname, options.port);
      } catch (RuntimeException ex) {
        LOGGER.log(Level.WARNING, "Connection failed for " + client.getGameProfile().getName(), ex);
      }
    }

    synchronized (this) {
      if (clients.isEmpty()) {
        running = false;
      }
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
    this.proxies = proxies == null ? null : List.copyOf(proxies);

  }

  public void setNames(List<String> names) {
    if (names != null && names.isEmpty()) {
      throw new IllegalArgumentException("At least one name is required");
    }
    this.names = names == null ? null : List.copyOf(names);
  }

  public void stop() {
    requestStop();

    LOGGER.info("Stopping bots...");

    List<Bot> toStop;
    synchronized (this) {
      toStop = List.copyOf(clients);
      clients.clear();
    }
    for (Bot bot : toStop) {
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

    LOGGER.info("All bots stopped.");
  }

  /** Signals an in-progress run to stop without waiting for bot cleanup. */
  public void requestStop() {
    running = false;
  }

  public ExecutorService getThreadPool() {
    return threadPool;
  }

  public boolean isRunning() {
    return running;
  }

  public int sendSayToConnectedBots(String message) {
    if (message == null || message.isBlank()) {
      throw new IllegalArgumentException("The say message must not be empty");
    }

    List<Bot> botSnapshot;
    synchronized (this) {
      botSnapshot = List.copyOf(clients);
    }

    int sentCount = 0;
    for (Bot bot : botSnapshot) {
      if (!bot.isOnline()) {
        continue;
      }
      try {
        bot.sendChatMessage(message);
        sentCount++;
      } catch (RuntimeException ex) {
        LOGGER.log(Level.WARNING,
            "Could not send say message from " + bot.getGameProfile().getName(), ex);
      }
    }

    LOGGER.log(Level.INFO, "Say message sent by {0} connected bots", sentCount);
    return sentCount;
  }

}
