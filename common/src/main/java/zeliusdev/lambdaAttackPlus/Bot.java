package zeliusdev.lambdaAttackPlus;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

public class Bot {
  public static final char COMMAND_IDENTIFIER = '/';
  private static final String HASH_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

  private final Options options;

  private final Logger logger;

  private final UniversalProtocol account;

  private EntitiyLocation location;

  private float health = -1;

  private float food = -1;

  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
  private final AtomicBoolean autoMessagesStarted = new AtomicBoolean();

  public Bot(Options options, UniversalProtocol account) {
    this.options = options;
    this.account = account;

    this.logger = Logger.getLogger(account.getAccountProfile().getName());
    this.logger.setParent(LambdaLogger.getLogger());
    account.setLogger(this.logger);
    account.setJoinCallback(this::onJoin);
  }

  public void onJoin() {
    if (options.autoRegister) {
      String password = "LambdaAttackPlus1234";

      sendCommandMessage("/register " + password + " " + password);

      CompletableFuture.delayedExecutor(1, TimeUnit.SECONDS)
          .execute(() -> sendCommandMessage("/register " + password));

      CompletableFuture.delayedExecutor(2, TimeUnit.SECONDS)
          .execute(() -> sendCommandMessage("/login " + password));

      CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS)
          .execute(() -> sendCommandMessage("/login " + password));
    }

    startAutoMessage(options.spamMessage);
  }

  public void sendCommandMessage(String message) {
    account.sendCommand(message);
  }

  public void sendChatMessage(String message) {
    account.sendChatMessage(message);
  }

  public void startAutoMessage(String message) {
    List<String> configuredMessages = message.lines()
        .map(String::trim)
        .filter(line -> !line.isEmpty())
        .toList();
    if (configuredMessages.isEmpty() || !autoMessagesStarted.compareAndSet(false, true)) {
      return;
    }

    List<String> messages = options.appendRandomMessageSuffix
        ? addUniqueSuffixes(configuredMessages)
        : configuredMessages;
    int[] nextMessage = { 0 };
    scheduler.scheduleAtFixedRate(() -> {
      if (isOnline()) {
        sendChatMessage(messages.get(nextMessage[0]));
        nextMessage[0] = (nextMessage[0] + 1) % messages.size();
      }
    }, options.messageIntervalSeconds, options.messageIntervalSeconds, TimeUnit.SECONDS);
  }

  private List<String> addUniqueSuffixes(List<String> messages) {
    List<String> messagesWithSuffixes = new ArrayList<>(messages.size());
    Set<String> usedSuffixes = new HashSet<>();
    for (String message : messages) {
      messagesWithSuffixes.add(message + " #" + createUniqueSuffix(usedSuffixes));
    }
    return List.copyOf(messagesWithSuffixes);
  }

  private String createUniqueSuffix(Set<String> usedSuffixes) {
    String suffix;
    do {
      char[] available = HASH_CHARACTERS.toCharArray();
      StringBuilder value = new StringBuilder(5);
      for (int index = 0; index < 5; index++) {
        int selected = index + ThreadLocalRandom.current().nextInt(available.length - index);
        char character = available[selected];
        available[selected] = available[index];
        available[index] = character;
        value.append(character);
      }
      suffix = value.toString();
    } while (!usedSuffixes.add(suffix));
    return suffix;
  }

  public boolean isOnline() {
    return account.isConnected();
  }

  public EntitiyLocation getLocation() {
    return location;
  }

  public void setLocation(EntitiyLocation location) {
    this.location = location;
  }

  public double getHealth() {
    return health;
  }

  public void setHealth(float health) {
    this.health = health;
  }

  public float getFood() {
    return food;
  }

  public void setFood(float food) {
    this.food = food;
  }

  public Logger getLogger() {
    return logger;
  }

  public AccountProfile getGameProfile() {
    return account.getAccountProfile();
  }

  public void disconnect() {
    account.disconnect();
    scheduler.shutdownNow();
  }

  public boolean isTerminated() {
    return !account.isConnected() && scheduler.isTerminated();
  }

  public void connect(String hostname, int port) {
    account.connect(hostname, port);
  }
}
