
package zeliusdev.lambdaAttackPlus.versions.v1_21_11;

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
    } else if (packet instanceof ClientboundResourcePackPushPacket resourcePack) {
      UUID packId = resourcePack.getId();

      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.ACCEPTED));
      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.DOWNLOADED));
      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.SUCCESSFULLY_LOADED));
    } else if (packet instanceof ClientboundSystemChatPacket chatPacket) {
      Component message = chatPacket.getContent();
      String plainText = PlainTextComponentSerializer.plainText().serialize(message);
      logger.info("Received Message: " + plainText);
    }
  }

  @Override
  public void disconnected(DisconnectedEvent event) {

    String reason = PlainTextComponentSerializer.plainText().serialize(event.getReason().asComponent());

    if (event.getCause() != null) {
      logger.log(Level.WARNING, "Disconnect cause: {0}", event.getCause().getMessage());
    } else {
      logger.log(Level.WARNING, "Disconnected: {0}", reason);

    }
  }
}
