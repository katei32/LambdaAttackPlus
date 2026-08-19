package zeliusdev.lambdaAttackPlus;

import java.util.concurrent.CountDownLatch;

import org.geysermc.mcprotocollib.network.event.session.ConnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;

import zeliusdev.lambdaAttackPlus.Bot.Bot;
import zeliusdev.lambdaAttackPlus.versions.v1_21_11.ProtocolWrapper;

public class App {

  public String getGreeting() {
    return "Hello World!";
  }

  public static void main(String[] args) {

    if (args.length < 2) {
      System.out.println("Usage: <IP> <PORT>");
      return;
    }

    String host = args[0];
    int port;

    try {
      port = Integer.parseInt(args[1]);
    } catch (NumberFormatException e) {
      System.out.println("[ERROR] Invalid port: " + args[1]);
      return;
    }

    System.out.println("[TEST] Starting LambdaAttackPlus");
    System.out.println("[TEST] Connecting to " + host + ":" + port);

    GameVersion version = GameVersion.VERSION_1_21_11;

    ProtocolWrapper protocol = new ProtocolWrapper("LambdaTest");

    Options options = new Options(
        host,
        port,
        1,
        0,
        "LambdaTest",
        version,
        false);

    Bot bot = new Bot(options, protocol);

    CountDownLatch latch = new CountDownLatch(1);

    try {
      bot.connect(host, port);

      System.out.println("[TEST] Bot started.");
      System.out.println("[TEST] Waiting for connection...");

      latch.await();

    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();

      System.out.println("[TEST] Interrupted.");

      bot.disconnect();

    } catch (Exception e) {
      System.out.println("[TEST] Error:");
      e.printStackTrace();
    }
  }
}
