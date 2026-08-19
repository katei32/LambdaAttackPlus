package zeliusdev.lambdaAttackPlus.Bot.listener;

import java.util.logging.Level;

import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;

import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;
import zeliusdev.lambdaAttackPlus.Options;
import zeliusdev.lambdaAttackPlus.Bot.Bot;

public abstract class SessionListener extends SessionAdapter {

  protected final Options options;

  protected final Bot owner;

  public SessionListener(Options options, Bot owner) {
    this.options = options;
    this.owner = owner;

  }

  @Override
  public void disconnected(DisconnectedEvent disconnectedEvent) {
    String reason = disconnectedEvent.getReason().toString();
    owner.getLogger().log(Level.INFO, "Disconnected: {0}", reason);
  }

  public void onJoin() {
    if (options.autoRegister) {
      String password = LambdaAttackPlus.PROJECT_NAME;
      owner.sendMessage(Bot.COMMAND_IDENTIFIER + "register " + password + ' ' + password);
      owner.sendMessage(Bot.COMMAND_IDENTIFIER + "login " + password);
    }
  }
}
