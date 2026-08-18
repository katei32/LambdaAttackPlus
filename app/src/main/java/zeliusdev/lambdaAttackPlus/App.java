
package zeliusdev.lambdaAttackPlus;

import java.util.concurrent.CountDownLatch;

import zeliusdev.lambdaAttackPlus.Bot.Bot;

public class App {
  public String getGreeting() {
    return "Hello World!";
  }

  public static void main(String[] args) {
    if (args.length < 2) {
      System.out.println("Error USE: <IP> <PORT>");
      return;
    }

    System.out.println("Running...");

    String HOSTNAME = args[0];
    String PORT = args[1];

    CountDownLatch latch = new CountDownLatch(1);
    Bot bot = new Bot("lambdaAttackPlus", HOSTNAME, PORT);
    bot.connect();

    try {
      latch.await();
    } catch (Exception e) {

    }

  }
}
