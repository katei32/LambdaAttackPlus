package zeliusdev.lambdaAttackPlus.gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

import javax.swing.JFileChooser;
import javax.swing.JFrame;

import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;
import zeliusdev.lambdaAttackPlus.ProxySettings;

public class LoadProxiesListener implements ActionListener {

  private final LambdaAttackPlus botManager;

  private final JFrame frame;

  private final JFileChooser fileChooser;

  public LoadProxiesListener(
      LambdaAttackPlus botManager,
      JFrame frame,
      JFileChooser fileChooser) {

    this.botManager = botManager;
    this.frame = frame;
    this.fileChooser = fileChooser;
  }

  @Override
  public void actionPerformed(ActionEvent actionEvent) {

    int returnVal = fileChooser.showOpenDialog(frame);

    if (returnVal == JFileChooser.APPROVE_OPTION) {

      Path proxyFile = fileChooser.getSelectedFile().toPath();

      LambdaAttackPlus.getLogger().log(
          Level.INFO,
          "Opening: {0}.",
          proxyFile.getFileName());

      botManager.getThreadPool().submit(() -> {

        try {

          List<ProxySettings> proxies = Files.readAllLines(proxyFile).stream()
              .map(String::trim)
              .filter(line -> !line.isEmpty() && !line.startsWith("#"))
              .distinct()
              .map(line -> {
                int separator = line.lastIndexOf(':');
                if (separator < 1 || separator == line.length() - 1) {
                  throw new IllegalArgumentException("Expected proxy as host:port: " + line);
                }
                String host = line.substring(0, separator).trim();
                int port = Integer.parseInt(line.substring(separator + 1).trim());
                if (port < 1 || port > 65535) {
                  throw new IllegalArgumentException("Proxy port out of range: " + line);
                }

                return new ProxySettings(host, port, "", "");
              })
              .collect(Collectors.toList());

          LambdaAttackPlus.getLogger().log(
              Level.INFO,
              "Loaded {0} proxies",
              proxies.size());

          botManager.setProxies(proxies);

        } catch (Exception ex) {

          LambdaAttackPlus.getLogger().log(
              Level.SEVERE,
              "Failed to load proxies",
              ex);
        }
      });
    }
  }
}
