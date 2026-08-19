package zeliusdev.lambdaAttackPlus.versions.v1_21_11;

import zeliusdev.lambdaAttackPlus.GameVersion;
import zeliusdev.lambdaAttackPlus.UniversalProtocol;
import zeliusdev.lambdaAttackPlus.ProtocolProvider;

public class ProtocolProvider12111 implements ProtocolProvider {

  @Override
  public GameVersion getGameVersion() {
    return GameVersion.VERSION_1_21_11;
  }

  @Override
  public UniversalProtocol create(String username) {
    return new ProtocolWrapper(username);
  }
}
