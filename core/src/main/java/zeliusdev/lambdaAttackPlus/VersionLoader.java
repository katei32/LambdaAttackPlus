package zeliusdev.lambdaAttackPlus;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class VersionLoader {

  private static final Map<GameVersion, ProtocolProvider> PROVIDERS = new ConcurrentHashMap<>();

  private VersionLoader() {
  }

  public static ProtocolProvider load(GameVersion version) {
    if (version == null) {
      throw new IllegalArgumentException("Game version is required");
    }
    return PROVIDERS.computeIfAbsent(version, VersionLoader::loadProvider);
  }

  private static ProtocolProvider loadProvider(GameVersion version) {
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
      case VERSION_1_21_7 -> "v1_21_7.jar";
      case VERSION_1_21_6 -> "v1_21_6.jar";
      case VERSION_1_21_5 -> "v1_21_5.jar";
      case VERSION_1_21_4 -> "v1_21_4.jar";
      case VERSION_26_2 -> "v26_2.jar";
      case VERSION_26_1 -> "v26_1.jar";
      case VERSION_26_3 -> "v26_3.jar";
      case VERSION_26_4 -> "v26_4.jar";
    };

    String projectDir = System.getProperty("lambda.projectDir");

    if (projectDir != null) {
      File externalJar = new File(
          projectDir,
          "versions/" + fileName);

      if (externalJar.exists()) {
        return externalJar;
      }
    }

    File distributionJar = getJarBesideApplication(fileName);
    if (distributionJar != null && distributionJar.exists()) {
      return distributionJar;
    }

    File externalJar = new File("versions", fileName);

    if (externalJar.exists()) {
      return externalJar;
    }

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

  private static File getJarBesideApplication(String fileName) throws IOException {
    java.security.CodeSource codeSource = VersionLoader.class.getProtectionDomain().getCodeSource();
    if (codeSource == null) {
      return null;
    }

    URL location = codeSource.getLocation();
    if (location == null || !"file".equalsIgnoreCase(location.getProtocol())) {
      return null;
    }

    try {
      File applicationLocation = new File(location.toURI());
      File applicationDirectory = applicationLocation.isDirectory()
          ? applicationLocation
          : applicationLocation.getParentFile();
      return new File(applicationDirectory, "versions/" + fileName);
    } catch (URISyntaxException ex) {
      throw new IOException("Could not locate the application directory", ex);
    }
  }

  private static String getProviderClass(GameVersion version) {

    return switch (version) {
      case VERSION_1_21_9 ->
        "zeliusdev.lambdaAttackPlus.versions.v1_21_9.ProtocolProvider1219";

      case VERSION_1_21_11 ->
        "zeliusdev.lambdaAttackPlus.versions.v1_21_11.ProtocolProvider12111";

      case VERSION_26_2 -> "zeliusdev.lambdaAttackPlus.versions.v26_2.ProtocolProvider262";

      case VERSION_26_1 -> "zeliusdev.lambdaAttackPlus.versions.v26_1.ProtocolProvider261";

      case VERSION_1_21_7 -> "zeliusdev.lambdaAttackPlus.versions.v1_21_7.ProtocolProvider1217";

      case VERSION_1_21_6 -> "zeliusdev.lambdaAttackPlus.versions.v1_21_6.ProtocolProvider1216";

      case VERSION_1_21_5 -> "zeliusdev.lambdaAttackPlus.versions.v1_21_5.ProtocolProvider1215";

      case VERSION_1_21_4 -> "zeliusdev.lambdaAttackPlus.versions.v1_21_4.ProtocolProvider1214";

      case VERSION_26_3 -> "zeliusdev.lambdaAttackPlus.versions.v26_3.ProtocolProvider263";

      case VERSION_26_4 -> "zeliusdev.lambdaAttackPlus.versions.v26_4.ProtocolProvider264";
    };
  }
}
