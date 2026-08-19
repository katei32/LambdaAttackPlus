package zeliusdev.lambdaAttackPlus.listener;

public interface BotSessionHandler {

  void onJoin();

  void onChat(String message);

  void onDisconnect(String reason);

  void onPosition(double x, double y, double z, float pitch, float yaw);

  void onHealth(float health, int food);

}
