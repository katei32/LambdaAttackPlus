package zeliusdev.lambdaAttackPlus;

import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;

public interface UniversalProtocol {

  GameProfile getProfile();

  MinecraftProtocol getProtocol();

  GameVersion getGameVersion();
}
