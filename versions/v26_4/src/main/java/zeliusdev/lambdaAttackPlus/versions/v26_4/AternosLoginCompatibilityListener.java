package zeliusdev.lambdaAttackPlus.versions.v26_4;

import java.util.logging.Logger;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.compression.CompressionConfig;
import org.geysermc.mcprotocollib.network.compression.ZlibCompression;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.ClientListener;
import org.geysermc.mcprotocollib.protocol.data.ProtocolState;
import org.geysermc.mcprotocollib.protocol.data.handshake.HandshakeIntent;
import org.geysermc.mcprotocollib.protocol.packet.login.clientbound.ClientboundLoginDisconnectPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.serverbound.ServerboundLoginAcknowledgedPacket;

/** Handles the profile-shaped login response observed from Aternos Vanilla. */
final class AternosLoginCompatibilityListener extends ClientListener {

  private final Logger logger;

  AternosLoginCompatibilityListener(Logger logger) {
    super(HandshakeIntent.LOGIN);
    this.logger = logger;
  }

  @Override
  public void packetReceived(Session session, Packet packet) {
    if (packet instanceof ClientboundLoginDisconnectPacket disconnect
        && disconnect.getLegacyLoginProfile() != null) {
      logger.info("Received offline login profile from server; acknowledging login");

      // The observed response is compression-framed even though it uses the
      // legacy profile-only login success shape.
      session.setCompression(new CompressionConfig(256, new ZlibCompression(), false));
      session.send(new ServerboundLoginAcknowledgedPacket(), () -> {
        session.switchInboundState(() -> session.getPacketProtocol()
            .setInboundState(ProtocolState.CONFIGURATION));
        session.switchOutboundState(() -> session.getPacketProtocol()
            .setOutboundState(ProtocolState.CONFIGURATION));
      });
      return;
    }

    super.packetReceived(session, packet);
  }
}
