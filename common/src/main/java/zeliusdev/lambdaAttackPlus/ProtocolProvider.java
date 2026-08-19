package zeliusdev.lambdaAttackPlus;

public interface ProtocolProvider {

  GameVersion getGameVersion();

  UniversalProtocol create(String username);
}
