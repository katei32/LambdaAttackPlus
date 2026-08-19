package zeliusdev.lambdaAttackPlus.versions.v1_21_11;

import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;

import zeliusdev.lambdaAttackPlus.GameVersion;
import zeliusdev.lambdaAttackPlus.UniversalProtocol;

public class ProtocolWrapper extends MinecraftProtocol implements UniversalProtocol {

  private final GameProfile profile;

  public ProtocolWrapper(String username) {
    super(username);
    this.profile = new GameProfile("", username);
  }

  @Override
  public GameProfile getProfile() {
    return profile;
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
