package zeliusdev.lambdaAttackPlus;

import java.util.Arrays;
import java.util.stream.Collectors;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

public class CommandLineParser {

  private final Options options;

  private final StringOption hostOption;
  private final IntOption portOption;
  private final StringOption versionOption;
  private final StringOption SpamMessageOption;

  private final IntOption amountOption;
  private final IntOption joinDelayOption;
  private final IntOption messageIntervalOption;
  private final IntOption botsPerProxyOption;
  private final StringOption nameFormatOption;

  private final Option autoRegisterOption;
  private final Option skipFirstMessageCooldownOption;
  private final Option shuffleAccountsOption;
  private final Option shuffleProxiesOption;
  private final Option helpOption;

  private CommandLine cmd;

  static class ParseResult {
    final boolean showHelp;
    final zeliusdev.lambdaAttackPlus.Options options;

    ParseResult(boolean showHelp, zeliusdev.lambdaAttackPlus.Options options) {
      this.showHelp = showHelp;
      this.options = options;
    }
  }

  static ParseResult parse(String[] args) throws ParseException {
    CommandLineParser cli = new CommandLineParser();
    cli.doParse(args);

    return new ParseResult(
        cli.shouldPrintHelp(),
        new zeliusdev.lambdaAttackPlus.Options(
            cli.getHostname(),
            cli.getPort(),
            cli.getAmount(),
            cli.getJoinDelayMs(),
            cli.getBotNameFormat(),
            cli.getGameVersion(),
            cli.getAutoRegister(), cli.getSpamMessage(), cli.getMessageIntervalSeconds(),
            true,
            cli.getShuffleAccounts(), cli.getShuffleProxies(), !cli.skipFirstMessageCooldown(),
            cli.getBotsPerProxy()));
  }

  static void printHelp() {
    HelpFormatter formatter = new HelpFormatter();
    formatter.printHelp(LambdaAttackPlus.getProjectName(), new CommandLineParser().options);
  }

  private CommandLineParser() {
    options = new Options();

    hostOption = new StringOption(new Option("h", "host", true, "The hostname to connect to. Defaults to 127.0.0.1"),
        "127.0.0.1");
    options.addOption(hostOption.option);

    portOption = new IntOption(new Option("p", "port", true, "The port to connect to. Defaults to 25565"), 25565);
    options.addOption(portOption.option);

    amountOption = new IntOption(
        new Option("c", "count", true, "The amount of bots to connect to the server. Defaults to 20"), 20);
    options.addOption(amountOption.option);

    joinDelayOption = new IntOption(
        new Option("d", "delay", true, "The delay between bot spawns, in milliseconds. Defaults to 250"), 250);
    options.addOption(joinDelayOption.option);

    botsPerProxyOption = new IntOption(new Option(null, "bots-per-proxy", true,
        "Number of consecutive bots assigned to each proxy. Defaults to 5"), 5);
    options.addOption(botsPerProxyOption.option);

    nameFormatOption = new StringOption(new Option("n", "name", true,
        "The format for bot names. Requires exactly one integer placeholder '%d'. Defaults to 'Bot_%d'"), "Bot_%d");
    options.addOption(nameFormatOption.option);

    SpamMessageOption = new StringOption(
        new Option("m", "message", true, "Optional chat message to send after joining. Disabled by default"),
        "");
    options.addOption(SpamMessageOption.option);

    messageIntervalOption = new IntOption(new Option("i", "message-interval", true,
        "Interval between rotating chat messages in seconds. Defaults to 5"), 5);
    options.addOption(messageIntervalOption.option);

    versionOption = new StringOption(
        new Option("v", "version", true, "The Minecraft version of the server to connect to. Defaults to 1.21.11"),
        GameVersion.VERSION_1_21_11.getVersion());
    options.addOption(versionOption.option);

    autoRegisterOption = new Option("r", "register", false,
        "Makes Bots run the /register and /login command after joining with username and password being "
            + LambdaAttackPlus.getProjectName());
    options.addOption(autoRegisterOption);

    skipFirstMessageCooldownOption = new Option(null, "no-initial-message-cooldown", false,
        "Send the first configured chat message immediately after joining");
    options.addOption(skipFirstMessageCooldownOption);

    shuffleAccountsOption = new Option(null, "shuffle-accounts", false,
        "Randomize the account order before connecting");
    options.addOption(shuffleAccountsOption);

    shuffleProxiesOption = new Option(null, "shuffle-proxies", false,
        "Randomize proxy assignment order");
    options.addOption(shuffleProxiesOption);

    helpOption = new Option(null, "help", false, "Displays this help page");
    options.addOption(helpOption);
  }

  private void doParse(String[] args) throws ParseException {
    org.apache.commons.cli.CommandLineParser parser = new DefaultParser();
    cmd = parser.parse(options, args);
  }

  private boolean shouldPrintHelp() {
    return cmd.hasOption(helpOption.getLongOpt());
  }

  private String getHostname() throws ParseException {
    return hostOption.get(cmd);
  }

  private int getPort() throws ParseException {
    return portOption.get(cmd);
  }

  private int getAmount() throws ParseException {
    return amountOption.get(cmd);
  }

  private int getJoinDelayMs() throws ParseException {
    return joinDelayOption.get(cmd);
  }

  private int getBotsPerProxy() throws ParseException {
    return botsPerProxyOption.get(cmd);
  }

  private int getMessageIntervalSeconds() throws ParseException {
    return messageIntervalOption.get(cmd);
  }

  private String getBotNameFormat() throws ParseException {
    return nameFormatOption.get(cmd);
  }

  private String getSpamMessage() throws ParseException {
    return SpamMessageOption.get(cmd);
  }

  private GameVersion getGameVersion() throws ParseException {
    String value = versionOption.get(cmd);
    GameVersion gameVersion = GameVersion.findByName(value);

    if (gameVersion == null) {
      throw new ParseException(String.format("Unsupported Minecraft version: %s.%nSupported versions are: %s", value,
          Arrays.stream(GameVersion.values())
              .map(GameVersion::getVersion)
              .collect(Collectors.joining(", "))));
    }

    return gameVersion;
  }

  private boolean getAutoRegister() {
    return cmd.hasOption(autoRegisterOption.getOpt());
  }

  private boolean skipFirstMessageCooldown() {
    return cmd.hasOption(skipFirstMessageCooldownOption.getLongOpt());
  }

  private boolean getShuffleAccounts() {
    return cmd.hasOption(shuffleAccountsOption.getLongOpt());
  }

  private boolean getShuffleProxies() {
    return cmd.hasOption(shuffleProxiesOption.getLongOpt());
  }

  private static class TypedOption<T> {
    final Option option;
    final T defaultValue;

    TypedOption(Option option, T defaultValue, Class typeClass) {
      this.option = option;
      this.option.setType(typeClass);

      this.defaultValue = defaultValue;
    }

    @SuppressWarnings("unchecked")
    T convertParsedToType(Object parsed) {
      return (T) parsed;
    }

    T get(CommandLine cmd) throws ParseException {
      T value = convertParsedToType(cmd.getParsedOptionValue(option.getOpt()));
      return value != null ? value : defaultValue;
    }
  }

  private static class StringOption extends TypedOption<String> {
    StringOption(Option option, String defaultValue) {
      super(option, defaultValue, String.class);
    }
  }

  private static class IntOption extends TypedOption<Integer> {
    IntOption(Option option, int defaultValue) {
      super(option, defaultValue, Number.class);
    }

    @Override
    Integer convertParsedToType(Object parsed) {
      Number number = (Number) parsed;
      if (number == null) {
        return null;
      }

      return number.intValue();
    }
  }

}
