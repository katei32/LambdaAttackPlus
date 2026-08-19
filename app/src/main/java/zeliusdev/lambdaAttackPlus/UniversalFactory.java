package zeliusdev.lambdaAttackPlus;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundChatCommandPacket;

public class UniversalFactory {
  public static UniversalProtocol authenticate(GameVersion gameVersion, String username) {
    switch (gameVersion) {
      case VERSION_1_21_11:
        return new zeliusdev.lambdaAttackPlus.versions.v1_21_11.ProtocolWrapper(username);
      default:
        throw new IllegalArgumentException("Invalid game version");
    }
  }

  public static void sendCommandChatMessage(
      GameVersion gameVersion,
      String message,
      Session session) {
    switch (gameVersion) {
      case VERSION_1_21_11:
        if (message.startsWith("/")) {
          message = message.substring(1);
        }

        session.send(new ServerboundChatCommandPacket(message));
        break;

      default:
        throw new IllegalArgumentException("Invalid game version");
    }
  }
}
