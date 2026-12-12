package zeliusdev.lambdaAttackPlus.versions.v26_2;

import zeliusdev.lambdaAttackPlus.SessionLogSupport;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.logging.Logger;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.ConnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundResourcePackPushPacket;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundResourcePackPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;

import org.geysermc.mcprotocollib.protocol.data.game.ResourcePackStatus;

public class SessionListener extends SessionAdapter {

  private final Logger logger;
  private final Runnable joinCallback;
  private final Consumer<String> clickCommandCallback;
  private final Runnable offlineModeSelectionCallback;
  private final Consumer<String> chatMessageCallback;
  private final AtomicBoolean offlineSelectionHandled = new AtomicBoolean();

  private volatile boolean loggedIn = false;

  public SessionListener(Logger logger, Runnable joinCallback, Consumer<String> clickCommandCallback,
      Runnable offlineModeSelectionCallback, Consumer<String> chatMessageCallback) {
    this.logger = logger;
    this.joinCallback = joinCallback;
    this.clickCommandCallback = clickCommandCallback;
    this.offlineModeSelectionCallback = offlineModeSelectionCallback;
    this.chatMessageCallback = chatMessageCallback;
  }

  @Override
  public void connected(ConnectedEvent event) {
    loggedIn = false;
    logger.info("Socket connected, authenticating / waiting for login...");
  }

  @Override
  public void packetReceived(Session session, Packet packet) {

    if (packet instanceof ClientboundLoginPacket) {
      loggedIn = true;
      logger.info("Login successful: now in the server.");

      if (joinCallback != null) {
        joinCallback.run();
      }

    } else if (packet instanceof ClientboundResourcePackPushPacket resourcePack) {
      UUID packId = resourcePack.getId();

      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.ACCEPTED));
      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.DOWNLOADED));
      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.SUCCESSFULLY_LOADED));

    } else if (packet instanceof ClientboundSystemChatPacket chatPacket) {
      Component message = chatPacket.getContent();
      String plainText = PlainTextComponentSerializer.plainText().serialize(message);
      selectOfflineMode(message);
      if (chatMessageCallback != null) {
        chatMessageCallback.accept(plainText);
      }
      if (SessionLogSupport.shouldLogChatMessage(plainText)) {
        logger.info("Received message: " + plainText);
      }
    }
  }

  private void selectOfflineMode(Component component) {
    if (offlineSelectionHandled.get()) {
      return;
    }
    ClickEvent clickEvent = findNoClickEvent(component);
    if (clickEvent != null && offlineSelectionHandled.compareAndSet(false, true)) {
      logger.info("Selecting the No option in the server prompt");
      clickCommandCallback.accept(((ClickEvent.Payload.Text) clickEvent.payload()).value());
      if (offlineModeSelectionCallback != null) {
        offlineModeSelectionCallback.run();
      }
    }
  }

  private ClickEvent findNoClickEvent(Component component) {
    String label = PlainTextComponentSerializer.plainText().serialize(component).trim();
    ClickEvent clickEvent = component.style().clickEvent();
    if (label.equalsIgnoreCase("No") && clickEvent != null
        && clickEvent.action() == ClickEvent.Action.RUN_COMMAND
        && clickEvent.payload() instanceof ClickEvent.Payload.Text text
        && text.value() != null && !text.value().isBlank()) {
      return clickEvent;
    }
    for (Component child : component.children()) {
      ClickEvent childEvent = findNoClickEvent(child);
      if (childEvent != null) {
        return childEvent;
      }
    }
    return null;
  }

  @Override
  public void disconnected(DisconnectedEvent event) {
    String reason = event.getReason() == null
        ? ""
        : PlainTextComponentSerializer.plainText().serialize(event.getReason().asComponent());
    SessionLogSupport.logDisconnect(logger, loggedIn, reason, event.getCause());
    loggedIn = false;
  }
}
