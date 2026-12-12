package zeliusdev.lambdaAttackPlus.gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;

public class LoadProxiesListener implements ActionListener {

  private static final long MAX_PROXY_FILE_BYTES = 1_048_576;

  private final LambdaAttackPlus botManager;

  private final JFrame frame;

  private final JFileChooser fileChooser;
  private final JButton startButton;

  public LoadProxiesListener(
      LambdaAttackPlus botManager,
      JFrame frame,
      JFileChooser fileChooser,
      JButton startButton) {

    this.botManager = botManager;
    this.frame = frame;
    this.fileChooser = fileChooser;
    this.startButton = startButton;
  }

  @Override
  public void actionPerformed(ActionEvent actionEvent) {

    int returnVal = fileChooser.showOpenDialog(frame);

    if (returnVal == JFileChooser.APPROVE_OPTION) {

      Path proxyFile = fileChooser.getSelectedFile().toPath();
      startButton.setEnabled(false);

      LambdaAttackPlus.getLogger().log(
          Level.INFO,
          "Opening: {0}.",
          proxyFile.getFileName());

      botManager.getThreadPool().submit(() -> {

        try {
          if (Files.size(proxyFile) > MAX_PROXY_FILE_BYTES) {
            throw new IllegalArgumentException("Proxy file is larger than 1 MB");
          }
          String contents = Files.readString(proxyFile, StandardCharsets.UTF_8);
          List<zeliusdev.lambdaAttackPlus.ProxySettings> proxies = ProxyListParser.parse(contents);

          LambdaAttackPlus.getLogger().log(
              Level.INFO,
              "Loaded {0} proxies",
              proxies.size());

          botManager.setProxies(proxies);
          SwingUtilities.invokeLater(() -> {
            startButton.setEnabled(!botManager.isRunning());
            JOptionPane.showMessageDialog(frame, "Loaded " + proxies.size() + " proxies.",
                "Proxies loaded", JOptionPane.INFORMATION_MESSAGE);
          });

        } catch (Exception ex) {

          LambdaAttackPlus.getLogger().log(
              Level.SEVERE,
              "Failed to load proxies",
              ex);
          SwingUtilities.invokeLater(() -> {
            startButton.setEnabled(!botManager.isRunning());
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid proxy list",
                JOptionPane.WARNING_MESSAGE);
          });
        }
      });
    }
  }
}
