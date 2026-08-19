package zeliusdev.lambdaAttackPlus;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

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

  private static File getJar(GameVersion version) throws IOException {

    String fileName = switch (version) {
      case VERSION_1_21_9 -> "v1_21_9.jar";
      case VERSION_1_21_11 -> "v1_21_11.jar";
    };

    // Directorio del proyecto durante ./gradlew run
    String projectDir = System.getProperty("lambda.projectDir");

    if (projectDir != null) {
      File externalJar = new File(
          projectDir,
          "versions/" + fileName);

      if (externalJar.exists()) {
        return externalJar;
      }
    }

    // Fallback: directorio de ejecución actual
    File externalJar = new File("versions", fileName);

    if (externalJar.exists()) {
      return externalJar;
    }

    // JAR embebido dentro de LambdaAttackPlus.jar
    String resourceName = "versions/" + fileName;

    InputStream input = VersionLoader.class
        .getClassLoader()
        .getResourceAsStream(resourceName);

    if (input == null) {
      throw new IllegalStateException(
          "Version JAR not found: " + fileName);
    }

    File tempJar = File.createTempFile(
        "LambdaAttackPlus-" + version + "-",
        ".jar");

    tempJar.deleteOnExit();

    try (input) {
      Files.copy(
          input,
          tempJar.toPath(),
          StandardCopyOption.REPLACE_EXISTING);
    }

    return tempJar;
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
