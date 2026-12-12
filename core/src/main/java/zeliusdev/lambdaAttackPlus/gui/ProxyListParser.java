package zeliusdev.lambdaAttackPlus.gui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import zeliusdev.lambdaAttackPlus.ProxySettings;

final class ProxyListParser {


  private ProxyListParser() {
  }

  static List<ProxySettings> parse(String contents) {
    List<ProxySettings> proxies = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    String[] lines = contents.split("\\R");

    for (int index = 0; index < lines.length; index++) {
      String line = lines[index].trim();
      if (line.isEmpty() || line.startsWith("#")) {
        continue;
      }

      int separator = line.lastIndexOf(':');
      if (separator < 1 || separator == line.length() - 1) {
        throw new IllegalArgumentException("Invalid proxy at line " + (index + 1)
            + ": expected host:port");
      }

      String host = line.substring(0, separator).trim();
      if (host.startsWith("[") && host.endsWith("]")) {
        host = host.substring(1, host.length() - 1);
      }
      int port;
      try {
        port = Integer.parseInt(line.substring(separator + 1).trim());
      } catch (NumberFormatException ex) {
        throw new IllegalArgumentException("Invalid proxy port at line " + (index + 1), ex);
      }
      if (host.isBlank() || port < 1 || port > 65535) {
        throw new IllegalArgumentException("Invalid proxy host or port at line " + (index + 1));
      }

      String key = host.toLowerCase(Locale.ROOT) + ":" + port;
      if (seen.add(key)) {
        proxies.add(new ProxySettings(host, port, "", ""));
 
      }
    }

    if (proxies.isEmpty()) {
      throw new IllegalArgumentException("The proxy list contains no valid entries");
    }
    return List.copyOf(proxies);
  }
}
