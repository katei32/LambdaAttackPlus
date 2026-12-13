package zeliusdev.lambdaAttackPlus;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Bot {
  public static final char COMMAND_IDENTIFIER = '/';
  private static final String HASH_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
  private static final ScheduledThreadPoolExecutor MESSAGE_SCHEDULER = createMessageScheduler();

  private static ScheduledThreadPoolExecutor createMessageScheduler() {
    int threadCount = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors()));
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(threadCount, task -> {
      Thread thread = new Thread(task, "lambda-bot-messages");
      thread.setDaemon(true);
      return thread;
    });
    scheduler.setRemoveOnCancelPolicy(true);
    scheduler.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
    scheduler.setContinueExistingPeriodicTasksAfterShutdownPolicy(false);
    scheduler.setKeepAliveTime(30, TimeUnit.SECONDS);
    scheduler.allowCoreThreadTimeOut(true);
    return scheduler;
  }

  private final Options options;

  private final Logger logger;

  private final UniversalProtocol account;

  private EntitiyLocation location;

  private float health = -1;

  private float food = -1;

  private final AtomicBoolean autoMessagesStarted = new AtomicBoolean();
  private final AtomicBoolean autoRegisterStarted = new AtomicBoolean();
  private final AtomicBoolean simpleRegisterRetried = new AtomicBoolean();
  private final AtomicBoolean loginSent = new AtomicBoolean();
  private volatile ScheduledFuture<?> autoMessageTask;

  public Bot(Options options, UniversalProtocol account) {
    this.options = options;
    this.account = account;

    this.logger = Logger.getLogger(account.getAccountProfile().getName());
    this.logger.setParent(LambdaLogger.getLogger());
    account.setLogger(this.logger);
    account.setJoinCallback(this::onJoin);
    account.setChatMessageCallback(this::onServerChatMessage);
    account.setAuthDialogPasswordSupplier(() -> options.autoRegister ? getAutoRegisterPassword() : null);
  }

  public void onJoin() {
    startAutoMessage(options.spamMessage);
  }

  private void onServerChatMessage(String message) {
    if (!options.autoRegister || !isOnline()) {
      return;
    }

    String normalized = message.toLowerCase(java.util.Locale.ROOT);
    if (normalized.contains("/register")) {
      if (looksLikeRegisterUsage(normalized) && autoRegisterStarted.compareAndSet(false, true)) {
        if (hasTwoPasswordArguments(normalized)) {
          logger.info("Submitting automatic registration command");
          sendCommandMessage("/register " + getAutoRegisterPassword() + " " + getAutoRegisterPassword());
        } else {
          logger.info("Submitting automatic registration command");
          sendCommandMessage("/register " + getAutoRegisterPassword());
        }
        return;
      }
      if (autoRegisterStarted.get() && !simpleRegisterRetried.get()
          && looksLikeUsageError(normalized)
          && simpleRegisterRetried.compareAndSet(false, true)) {
        if (hasTwoPasswordArguments(normalized)) {
          logger.info("Retrying automatic registration with two password arguments");
          sendCommandMessage("/register " + getAutoRegisterPassword() + " " + getAutoRegisterPassword());
        } else {
          logger.info("Retrying automatic registration with one password argument");
          sendCommandMessage("/register " + getAutoRegisterPassword());
        }
      }
      return;
    }
    if ((normalized.contains("/login") || normalized.contains("login")
        || normalized.contains("inicia sesión") || normalized.contains("inicia sesion")
        || normalized.contains("iniciar sesión") || normalized.contains("iniciar sesion"))
        && loginSent.compareAndSet(false, true)) {
      logger.info("Submitting automatic login command");
      sendCommandMessage("/login " + getAutoRegisterPassword());
    }
  }

  private boolean looksLikeRegisterUsage(String message) {
    return message.contains("/register")
        && (message.contains("<") || message.contains("contraseña") || message.contains("password")
            || message.contains("uso") || message.contains("usage"));
  }

  private boolean looksLikeUsageError(String message) {
    return message.contains("usage") || message.contains("uso") || message.contains("argument")
        || message.contains("syntax") || message.contains("sintaxis") || message.contains("formato");
  }

  private boolean hasTwoPasswordArguments(String message) {
    int placeholders = 0;
    for (int index = 0; index < message.length(); index++) {
      if (message.charAt(index) == '<') {
        placeholders++;
      }
    }
    return placeholders >= 2 || message.contains("contraseña contraseña")
        || message.contains("password password");
  }

  private String getAutoRegisterPassword() {
    return "LambdaAttackPlus1234";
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
    autoMessageTask = MESSAGE_SCHEDULER.scheduleAtFixedRate(() -> {
      if (isOnline()) {
        try {
          sendChatMessage(messages.get(nextMessage[0]));
          nextMessage[0] = (nextMessage[0] + 1) % messages.size();
        } catch (RuntimeException ex) {
          logger.log(Level.FINE, "Could not send an automatic chat message", ex);
          if (!isOnline()) {
            cancelAutoMessageTask();
          }
        }
      } else {
        cancelAutoMessageTask();
      }
    }, options.waitBeforeFirstMessage ? options.messageIntervalSeconds : 0,
        options.messageIntervalSeconds, TimeUnit.SECONDS);
  }

  private void cancelAutoMessageTask() {
    ScheduledFuture<?> task = autoMessageTask;
    if (task != null) {
      task.cancel(false);
    }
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
    cancelAutoMessageTask();
    account.disconnect();
  }

  public boolean isTerminated() {
    ScheduledFuture<?> task = autoMessageTask;
    return !account.isConnected() && (task == null || task.isDone());
  }

  public void connect(String hostname, int port) {
    account.connect(hostname, port);
  }
}
