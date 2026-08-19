package zeliusdev.lambdaAttackPlus.Bot.listener;

import java.util.UUID;
import java.util.logging.Level;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.data.game.ResourcePackStatus;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundResourcePackPushPacket;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundResourcePackPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerPositionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundSetHealthPacket;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import zeliusdev.lambdaAttackPlus.Options;
import zeliusdev.lambdaAttackPlus.Bot.Bot;
import zeliusdev.lambdaAttackPlus.Bot.EntitiyLocation;

public class SessionListener12111 extends SessionListener {
  public SessionListener12111(Options options, Bot owner) {
    super(options, owner);
  }

  public void packetReceived(Session session, Packet packet) {

    if (packet instanceof ClientboundSystemChatPacket chatPacket) {

      Component message = chatPacket.getContent();

      StringBuilder text = new StringBuilder();

      message.children().forEach(child -> {
        if (child instanceof TextComponent textComponent) {
          text.append(textComponent.content());
        }
      });

      if (message instanceof TextComponent textComponent) {
        text.insert(0, textComponent.content());
      }

      owner.getLogger().log(Level.INFO, "Received Message: {0}", text);

    } else if (packet instanceof ClientboundPlayerPositionPacket positionPacket) {

      double x = positionPacket.getPosition().getX();
      double y = positionPacket.getPosition().getY();
      double z = positionPacket.getPosition().getZ();

      float yaw = positionPacket.getYRot();
      float pitch = positionPacket.getXRot();

      EntitiyLocation location = new EntitiyLocation(x, y, z, pitch, yaw);

      owner.setLocation(location);

    } else if (packet instanceof ClientboundSetHealthPacket healthPacket) {

      owner.setHealth(healthPacket.getHealth());
      owner.setFood(healthPacket.getFood());

    } else if (packet instanceof ClientboundLoginPacket) {

      super.onJoin();
    } else if (packet instanceof ClientboundResourcePackPushPacket resourcePack) {
      UUID packId = resourcePack.getId();

      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.ACCEPTED));
      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.DOWNLOADED));
      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.SUCCESSFULLY_LOADED));
    }
  }
}
