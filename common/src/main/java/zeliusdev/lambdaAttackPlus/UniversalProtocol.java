package zeliusdev.lambdaAttackPlus;

import java.util.logging.Logger;

public interface UniversalProtocol {

  AccountProfile getAccountProfile();

  GameVersion getGameVersion();

  void setProxy(ProxySettings proxy);

  void connect(String host, int port);

  void sendCommand(String message);

  void sendChatMessage(String message);

  boolean isConnected();

  void setJoinCallback(Runnable callback);

  void setOfflineModeSelectionCallback(Runnable callback);

  void setChatMessageCallback(java.util.function.Consumer<String> callback);

  void setAuthDialogPasswordSupplier(java.util.function.Supplier<String> supplier);

  void setClickNoPremiumPrompt(boolean enabled);

  void setLogger(Logger logger);

  void disconnect();
}
