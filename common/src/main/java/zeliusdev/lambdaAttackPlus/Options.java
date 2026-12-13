package zeliusdev.lambdaAttackPlus;

import java.util.regex.Pattern;

public class Options {

  private static final Pattern MINECRAFT_NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");

  public final String hostname;
  public final int port;
  public final int amount;
  public final int joinDelayMs;
  public final String botNameFormat;
  public final GameVersion gameVersion;
  public final boolean autoRegister;
  public final AuthMode authMode;
  public final String spamMessage;
  public final int messageIntervalSeconds;
  public final boolean appendRandomMessageSuffix;
  public final boolean shuffleAccounts;
  public final boolean shuffleProxies;
  public final boolean waitBeforeFirstMessage;
  public final int botsPerProxy;
  public final int proxyConnectIntervalSeconds;

  public Options(String hostname, int port, int amount, int joinDelayMs,
      String botNameFormat, GameVersion gameVersion, boolean autoRegister, String spamMessage) {
    this(hostname, port, amount, joinDelayMs, botNameFormat, gameVersion, autoRegister, spamMessage, 5, true);
  }

  public Options(String hostname, int port, int amount, int joinDelayMs,
      String botNameFormat, GameVersion gameVersion, boolean autoRegister, String spamMessage,
      int messageIntervalSeconds) {
    this(hostname, port, amount, joinDelayMs, botNameFormat, gameVersion, autoRegister, spamMessage,
        messageIntervalSeconds, true);
  }

  public Options(String hostname, int port, int amount, int joinDelayMs,
      String botNameFormat, GameVersion gameVersion, boolean autoRegister, String spamMessage,
      int messageIntervalSeconds, boolean appendRandomMessageSuffix) {
    this(hostname, port, amount, joinDelayMs, botNameFormat, gameVersion, autoRegister, spamMessage,
        messageIntervalSeconds, appendRandomMessageSuffix, false, false);
  }

  public Options(String hostname, int port, int amount, int joinDelayMs,
      String botNameFormat, GameVersion gameVersion, boolean autoRegister, String spamMessage,
      int messageIntervalSeconds, boolean appendRandomMessageSuffix,
      boolean shuffleAccounts, boolean shuffleProxies) {
    this(hostname, port, amount, joinDelayMs, botNameFormat, gameVersion, autoRegister, spamMessage,
        messageIntervalSeconds, appendRandomMessageSuffix, shuffleAccounts, shuffleProxies, true, 5);
  }

  public Options(String hostname, int port, int amount, int joinDelayMs,
      String botNameFormat, GameVersion gameVersion, boolean autoRegister, String spamMessage,
      int messageIntervalSeconds, boolean appendRandomMessageSuffix,
      boolean shuffleAccounts, boolean shuffleProxies, boolean waitBeforeFirstMessage) {
    this(hostname, port, amount, joinDelayMs, botNameFormat, gameVersion, autoRegister, spamMessage,
        messageIntervalSeconds, appendRandomMessageSuffix, shuffleAccounts, shuffleProxies,
        waitBeforeFirstMessage, 5);
  }

  public Options(String hostname, int port, int amount, int joinDelayMs,
      String botNameFormat, GameVersion gameVersion, boolean autoRegister, String spamMessage,
      int messageIntervalSeconds, boolean appendRandomMessageSuffix,
      boolean shuffleAccounts, boolean shuffleProxies, boolean waitBeforeFirstMessage, int botsPerProxy) {
    this(hostname, port, amount, joinDelayMs, botNameFormat, gameVersion, autoRegister, spamMessage,
        messageIntervalSeconds, appendRandomMessageSuffix, shuffleAccounts, shuffleProxies,
        waitBeforeFirstMessage, botsPerProxy, AuthMode.CHAT);
  }

  public Options(String hostname, int port, int amount, int joinDelayMs,
      String botNameFormat, GameVersion gameVersion, boolean autoRegister, String spamMessage,
      int messageIntervalSeconds, boolean appendRandomMessageSuffix,
      boolean shuffleAccounts, boolean shuffleProxies, boolean waitBeforeFirstMessage, int botsPerProxy,
      AuthMode authMode) {
    this(hostname, port, amount, joinDelayMs, botNameFormat, gameVersion, autoRegister, spamMessage,
        messageIntervalSeconds, appendRandomMessageSuffix, shuffleAccounts, shuffleProxies,
        waitBeforeFirstMessage, botsPerProxy, authMode, 3);
  }

  public Options(String hostname, int port, int amount, int joinDelayMs,
      String botNameFormat, GameVersion gameVersion, boolean autoRegister, String spamMessage,
      int messageIntervalSeconds, boolean appendRandomMessageSuffix,
      boolean shuffleAccounts, boolean shuffleProxies, boolean waitBeforeFirstMessage, int botsPerProxy,
      AuthMode authMode, int proxyConnectIntervalSeconds) {
    if (hostname == null || hostname.isBlank()) {
      throw new IllegalArgumentException("Host must not be empty");
    }
    if (port < 1 || port > 65535) {
      throw new IllegalArgumentException("Port must be between 1 and 65535");
    }
    if (amount < 1 || amount > 1000) {
      throw new IllegalArgumentException("Amount must be between 1 and 1000");
    }
    if (joinDelayMs < 0 || joinDelayMs > 60000) {
      throw new IllegalArgumentException("Delay must be between 0 and 60000 ms");
    }
    if (botNameFormat == null || !botNameFormat.contains("%d")) {
      throw new IllegalArgumentException("Name format must include %d");
    }
    for (int index = 0; index < amount; index++) {
      String username;
      try {
        username = String.format(botNameFormat, index);
      } catch (RuntimeException ex) {
        throw new IllegalArgumentException("Invalid bot name format", ex);
      }
      if (!MINECRAFT_NAME.matcher(username).matches()) {
        throw new IllegalArgumentException("Generated Minecraft name is invalid: " + username
            + " (use 3–16 letters, numbers, or underscores)");
      }
    }
    if (gameVersion == null) {
      throw new IllegalArgumentException("A game version is required");
    }
    if (messageIntervalSeconds < 1 || messageIntervalSeconds > 3600) {
      throw new IllegalArgumentException("Message interval must be between 1 and 3600 seconds");
    }
    if (botsPerProxy < 1 || botsPerProxy > 1000) {
      throw new IllegalArgumentException("Bots per proxy must be between 1 and 1000");
    }
    if (proxyConnectIntervalSeconds < 1 || proxyConnectIntervalSeconds > 3600) {
      throw new IllegalArgumentException("Proxy connection interval must be between 1 and 3600 seconds");
    }
    this.hostname = hostname.trim();
    this.port = port;
    this.amount = amount;
    this.joinDelayMs = joinDelayMs;
    this.botNameFormat = botNameFormat;
    this.gameVersion = gameVersion;
    this.autoRegister = autoRegister;
    this.authMode = authMode == null ? AuthMode.CHAT : authMode;
    this.spamMessage = spamMessage == null ? "" : spamMessage.trim();
    this.messageIntervalSeconds = messageIntervalSeconds;
    this.appendRandomMessageSuffix = appendRandomMessageSuffix;
    this.shuffleAccounts = shuffleAccounts;
    this.shuffleProxies = shuffleProxies;
    this.waitBeforeFirstMessage = waitBeforeFirstMessage;
    this.botsPerProxy = botsPerProxy;
    this.proxyConnectIntervalSeconds = proxyConnectIntervalSeconds;
  }
}
