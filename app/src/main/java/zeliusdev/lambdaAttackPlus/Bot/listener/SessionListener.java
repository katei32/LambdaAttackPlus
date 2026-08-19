package zeliusdev.lambdaAttackPlus.Bot.listener;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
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
    Component reason = disconnectedEvent.getReason();
    StringBuilder text = new StringBuilder();
    reason.children().forEach(child -> {
      if (child instanceof TextComponent textComponent) {
        text.append(textComponent.content());
      }
    });
    if (reason instanceof TextComponent textComponent) {
      text.insert(0, textComponent.content());
    }

    Throwable cause = disconnectedEvent.getCause();
    if (cause != null) {
      owner.getLogger().log(Level.WARNING, "Disconnected: {0}", cause.getMessage());
    }
    owner.getLogger().log(Level.INFO, "Disconnected: {0}", text);
  }

  public void onJoin() {
    if (options.autoRegister) {
      String password = LambdaAttackPlus.PROJECT_NAME;
      owner.sendCommandMessage(Bot.COMMAND_IDENTIFIER + "register " + password + ' ' + password);
      CompletableFuture.delayedExecutor(1, TimeUnit.SECONDS)
          .execute(() -> owner.sendCommandMessage(Bot.COMMAND_IDENTIFIER + "login " + password));

    }
    if (options.spamMessage.isEmpty()) {
      return;
    }
    owner.startAutoMessage(options.spamMessage);
  }
}
