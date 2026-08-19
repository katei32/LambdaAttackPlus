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

          List<ProxySettings> proxies = Files.lines(proxyFile)
              .distinct()
              .map(line -> {

                String[] parts = line.trim().split(":");

                String host = parts[0];
                int port = Integer.parseInt(parts[1]);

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
