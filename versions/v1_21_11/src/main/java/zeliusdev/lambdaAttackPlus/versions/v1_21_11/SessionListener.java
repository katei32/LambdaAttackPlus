package zeliusdev.lambdaAttackPlus.versions.v1_21_11;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.ConnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;

public class SessionListener extends SessionAdapter {

  private final Logger logger;
  private final Runnable joinCallback;

  public SessionListener(Logger logger, Runnable joinCallback) {
    this.logger = logger;
    this.joinCallback = joinCallback;
  }

  @Override
  public void connected(ConnectedEvent event) {
    logger.info("Connected to server");
  }

  @Override
  public void packetReceived(Session session, Packet packet) {

    if (packet instanceof ClientboundLoginPacket) {

      logger.info("Received login packet");

      if (joinCallback != null) {
        joinCallback.run();
      }
    }
  }

  @Override
  public void disconnected(DisconnectedEvent event) {

    logger.log(
        Level.WARNING,
        "Disconnected: {0}",
        event.getReason());

    if (event.getCause() != null) {
      logger.log(
          Level.WARNING,
          "Disconnect cause",
          event.getCause());
    }
  }
}
