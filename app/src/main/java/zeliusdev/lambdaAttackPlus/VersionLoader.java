package zeliusdev.lambdaAttackPlus;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

public final class VersionLoader {

  private VersionLoader() {
  }

  public static ProtocolProvider load(GameVersion version) {

    try {
      File jar = getJar(version);

      URL url = jar.toURI().toURL();

      URLClassLoader loader = new URLClassLoader(
          new URL[] { url },
          VersionLoader.class.getClassLoader());

      Class<?> providerClass = Class.forName(
          getProviderClass(version),
          true,
          loader);

      return (ProtocolProvider) providerClass
          .getDeclaredConstructor()
          .newInstance();

    } catch (Exception ex) {
      throw new RuntimeException(
          "Failed to load protocol version " + version,
          ex);
    }
  }

  private static File getJar(GameVersion version) {

    String fileName = switch (version) {
      case VERSION_1_21_9 -> "v1_21_9.jar";
      case VERSION_1_21_11 -> "v1_21_11.jar";
    };

    File jar = new File(
        System.getProperty("user.dir"),
        "../versions/" + fileName);

    if (!jar.exists()) {
      throw new IllegalStateException(
          "Version JAR not found: " +
              jar.getAbsolutePath());
    }

    return jar;
  }

  private static String getProviderClass(GameVersion version) {

    return switch (version) {
      case VERSION_1_21_9 ->
        "zeliusdev.lambdaAttackPlus.versions.v1_21_9.ProtocolProvider1219";

      case VERSION_1_21_11 ->
        "zeliusdev.lambdaAttackPlus.versions.v1_21_11.ProtocolProvider12111";
    };
  }
}
