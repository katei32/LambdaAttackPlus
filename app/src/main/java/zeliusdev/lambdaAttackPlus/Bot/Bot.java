package zeliusdev.lambdaAttackPlus.Bot;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.network.ProxyInfo;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.network.session.ClientNetworkSession;

import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;
import zeliusdev.lambdaAttackPlus.Options;
import zeliusdev.lambdaAttackPlus.UniversalFactory;
import zeliusdev.lambdaAttackPlus.UniversalProtocol;
import zeliusdev.lambdaAttackPlus.Bot.listener.SessionListener12111;

public class Bot {
  public static final char COMMAND_IDENTIFIER = '/';

  private final Options options;

  private final ProxyInfo proxyInfo;

  private final Logger logger;

  private final UniversalProtocol account;

  private ClientNetworkSession session;

  private EntitiyLocation location;

  private float health = -1;

  private float food = -1;

  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

  public Bot(Options options, UniversalProtocol account) {
    this(options, account, null);
  }

  public Bot(Options options, UniversalProtocol account, ProxyInfo proxyInfo) {
    this.options = options;
    this.account = account;
    this.proxyInfo = proxyInfo;

    this.logger = Logger.getLogger(account.getProfile().getName());
    this.logger.setParent(LambdaAttackPlus.getLogger());
  }

  public void connect(String host, int port) {
    ClientNetworkSessionFactory builder = ClientNetworkSessionFactory.factory()
        .setRemoteSocketAddress(new InetSocketAddress(host, port))
        .setProtocol(account.getProtocol());

    if (proxyInfo != null) {
      builder.setProxy(proxyInfo);
    }

    session = builder.create();

    switch (account.getGameVersion()) {
      case VERSION_1_21_11:
        session.addListener(new SessionListener12111(options, this));
        break;
      default:
        throw new IllegalStateException("Unknown session listener");
    }

    session.connect();
  }

  public void sendCommandMessage(String message) {
    if (session != null) {
      UniversalFactory.sendCommandChatMessage(account.getGameVersion(), message, getSession());
    }
  }

  public void startAutoMessage(String message) {
    scheduler.scheduleAtFixedRate(() -> {
      if (isOnline()) {
        UniversalFactory.sendChatMessage(account.getGameVersion(), message, getSession());
      }
    }, 0, 5, TimeUnit.SECONDS);
  }

  public boolean isOnline() {
    return session != null && session.isConnected();
  }

  public Session getSession() {
    return session;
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

  public GameProfile getGameProfile() {
    return account.getProfile();
  }

  public ProxyInfo getProxy() {
    return proxyInfo;
  }

  public void disconnect() {
    if (session != null) {
      session.disconnect("Disconnect");
    }
  }

}
