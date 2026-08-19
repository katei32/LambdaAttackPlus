
package zeliusdev.lambdaAttackPlus;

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

  }
}
