package zeliusdev.lambdaAttackPlus.versions.v26_2;

import java.util.UUID;
import java.util.logging.Level;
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

import org.geysermc.mcprotocollib.protocol.data.game.ResourcePackStatus;

public class SessionListener extends SessionAdapter {

  private final Logger logger;
  private final Runnable joinCallback;

  private volatile boolean loggedIn = false;

  public SessionListener(Logger logger, Runnable joinCallback) {
    this.logger = logger;
    this.joinCallback = joinCallback;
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
      logger.info("Received message: " + plainText);
    }
  }

  @Override
  public void disconnected(DisconnectedEvent event) {

    String reason = PlainTextComponentSerializer.plainText().serialize(event.getReason().asComponent());

    if (!loggedIn) {
      logger.log(Level.WARNING, "Disconnected before completing login. Reason: {0}", reason);
    } else {
      logger.log(Level.WARNING, "Disconnected after login. Reason: {0}", reason);
    }

    if (event.getCause() != null) {
      logger.log(Level.WARNING, "Disconnect cause: " + event.getCause().getMessage(), event.getCause());
    }

    loggedIn = false;
  }
}
