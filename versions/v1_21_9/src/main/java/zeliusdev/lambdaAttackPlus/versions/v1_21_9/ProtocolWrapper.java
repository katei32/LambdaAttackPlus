package zeliusdev.lambdaAttackPlus.versions.v1_21_9;

import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.BitSet;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.geysermc.mcprotocollib.network.ProxyInfo;
import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.network.session.ClientNetworkSession;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundChatCommandPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundChatPacket;

import zeliusdev.lambdaAttackPlus.AccountProfile;
import zeliusdev.lambdaAttackPlus.GameVersion;
import zeliusdev.lambdaAttackPlus.ProxySettings;
import zeliusdev.lambdaAttackPlus.UniversalProtocol;

public class ProtocolWrapper extends MinecraftProtocol implements UniversalProtocol {

  private final AccountProfile profile;

  private ClientNetworkSession session;

  private Runnable joinCallback;

  private Runnable offlineModeSelectionCallback;

  private java.util.function.Consumer<String> chatMessageCallback;

  private java.util.function.Supplier<String> authDialogPasswordSupplier;

  private boolean clickNoPremiumPrompt;

  private ProxySettings proxy;

  private Logger logger;

  public ProtocolWrapper(String username) {
    super(username);
    this.profile = new AccountProfile(username);
  }

  @Override
  public void setProxy(ProxySettings proxy) {
    this.proxy = proxy;
  }

  @Override
  public AccountProfile getAccountProfile() {
    return profile;
  }

  @Override
  public GameVersion getGameVersion() {
    return GameVersion.VERSION_1_21_9;
  }

  @Override
  public void setLogger(Logger logger) {
    this.logger = logger;
  }

  @Override
  public void setJoinCallback(Runnable callback) {
    this.joinCallback = callback;
  }

  @Override
  public void setOfflineModeSelectionCallback(Runnable callback) {
    this.offlineModeSelectionCallback = callback;
  }

  @Override
  public void setChatMessageCallback(java.util.function.Consumer<String> callback) {
    this.chatMessageCallback = callback;
  }

  @Override
  public void setAuthDialogPasswordSupplier(java.util.function.Supplier<String> supplier) {
    this.authDialogPasswordSupplier = supplier;
  }

  @Override
  public void setClickNoPremiumPrompt(boolean enabled) {
    this.clickNoPremiumPrompt = enabled;
  }


  @Override
  public void connect(String host, int port) {

    logger.log(
        Level.INFO,
        "[{0}] Connecting to {1}:{2}",
        new Object[] { profile.getName(), host, port });

    ClientNetworkSessionFactory factory = ClientNetworkSessionFactory.factory()
        .setRemoteSocketAddress(
            InetSocketAddress.createUnresolved(host, port))
        .setProtocol(this);

    if (proxy != null) {
      InetSocketAddress address = new InetSocketAddress(
          proxy.getHost(),
          proxy.getPort());

      ProxyInfo proxyInfo = new ProxyInfo(
          ProxyInfo.Type.SOCKS4,
          address);

      factory.setProxy(proxyInfo);

      logger.log(
          Level.INFO,
          "[{0}] Using SOCKS4 proxy {1}:{2}",
          new Object[] {
              profile.getName(),
              proxy.getHost(),
              proxy.getPort()
          });
    }

    session = factory.create();
    session.setFlag(org.geysermc.mcprotocollib.network.BuiltinFlags.ATTEMPT_SRV_RESOLVE, true);

    session.addListener(
        new SessionListener(
            logger,
            joinCallback,
            this::sendCommand,
            offlineModeSelectionCallback,
            chatMessageCallback,
            authDialogPasswordSupplier,
            clickNoPremiumPrompt));

    session.connect();

    logger.log(
        Level.INFO,
        "[{0}] Connection initiated",
        profile.getName());
  }

  @Override
  public void sendCommand(String message) {
    if (message.startsWith("/")) {
      message = message.substring(1);
    }

    session.send(
        new ServerboundChatCommandPacket(message));
  }

  @Override
  public void sendChatMessage(String message) {
    session.send(
        new ServerboundChatPacket(
            message,
            Instant.now().toEpochMilli(),
            0L,
            null,
            0,
            new BitSet(),
            0));
  }

  @Override
  public boolean isConnected() {
    return session != null && session.isConnected();
  }

  @Override
  public void disconnect() {
    if (session != null) {
      session.disconnect("Manual Disconnect.");
      session = null;
    }
  }
}
