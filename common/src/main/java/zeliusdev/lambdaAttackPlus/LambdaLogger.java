package zeliusdev.lambdaAttackPlus;

import java.util.logging.Logger;

public final class LambdaLogger {

  public static final String PROJECT_NAME = "LambdaAttackPlus";
  private static final Logger LOGGER = Logger.getLogger(PROJECT_NAME);

  private LambdaLogger() {
  }

  public static Logger getLogger() {
    return LOGGER;
  }
}
