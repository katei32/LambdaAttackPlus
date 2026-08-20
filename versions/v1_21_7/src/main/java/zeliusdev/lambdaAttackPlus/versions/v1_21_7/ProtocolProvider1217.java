
package zeliusdev.lambdaAttackPlus.versions.v1_21_7;

import java.util.logging.Logger;

import zeliusdev.lambdaAttackPlus.GameVersion;
import zeliusdev.lambdaAttackPlus.ProtocolProvider;
import zeliusdev.lambdaAttackPlus.UniversalProtocol;

public class ProtocolProvider1217 implements ProtocolProvider {

  @Override
  public UniversalProtocol create(String username) {
    return new ProtocolWrapper(username);
  }

  @Override
  public void setLogger(UniversalProtocol protocol, Logger logger) {
    protocol.setLogger(logger);
  }

  @Override
  public GameVersion getGameVersion() {
    return GameVersion.VERSION_1_21_7;
  }
}
