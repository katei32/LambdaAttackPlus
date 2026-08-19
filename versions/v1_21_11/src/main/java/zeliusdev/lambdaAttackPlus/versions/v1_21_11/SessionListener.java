package zeliusdev.lambdaAttackPlus.versions.v1_21_11;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;

public class SessionListener extends SessionAdapter {

  private final Runnable joinCallback;
  private final Logger logger;

  public SessionListener(
      Logger logger,
      Runnable joinCallback) {

    this.logger = logger;
    this.joinCallback = joinCallback;
  }

  @Override
  public void packetReceived(
      Session session,
      Packet packet) {

    if (packet instanceof ClientboundLoginPacket) {

      logger.log(
          Level.INFO,
          "Connected to server.");

      if (joinCallback != null) {
        joinCallback.run();
      }

      return;
    }

    if (packet instanceof ClientboundSystemChatPacket chatPacket) {

      logger.log(
          Level.INFO,
          "Received Message: {0}",
          chatPacket.getContent());
    }
  }

  @Override
  public void disconnected(
      DisconnectedEvent event) {

    logger.log(
        Level.INFO,
        "Disconnected: {0}",
        event.getReason());

    if (event.getCause() != null) {
      logger.log(
          Level.WARNING,
          "Disconnect cause: {0}",
          event.getCause().getMessage());
    }
  }
}
