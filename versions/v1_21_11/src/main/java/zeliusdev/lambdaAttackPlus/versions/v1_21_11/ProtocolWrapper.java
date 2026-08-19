package zeliusdev.lambdaAttackPlus.versions.v1_21_11;

import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;

import zeliusdev.lambdaAttackPlus.GameVersion;
import zeliusdev.lambdaAttackPlus.UniversalProtocol;

public class ProtocolWrapper
    extends MinecraftProtocol
    implements UniversalProtocol {

  public ProtocolWrapper(String username) {
    super(username);
  }

  @Override
  public GameProfile getProfile() {
    return null;
  }

  @Override
  public MinecraftProtocol getProtocol() {
    return this;
  }

  @Override
  public GameVersion getGameVersion() {
    return GameVersion.VERSION_1_21_11;
  }
}
