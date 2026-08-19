package zeliusdev.lambdaAttackPlus;

import java.util.logging.Logger;

public interface ProtocolProvider {

  UniversalProtocol create(String username);

  void setLogger(UniversalProtocol protocol, Logger logger);

  GameVersion getGameVersion();
}
