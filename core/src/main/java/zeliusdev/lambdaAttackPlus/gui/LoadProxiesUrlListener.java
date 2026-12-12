package zeliusdev.lambdaAttackPlus.gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.logging.Level;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;
import zeliusdev.lambdaAttackPlus.ProxySettings;

public final class LoadProxiesUrlListener implements ActionListener {

  private static final int MAX_RESPONSE_BYTES = 1_048_576;
  private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(8))
      .followRedirects(HttpClient.Redirect.NORMAL)
      .build();

  private final LambdaAttackPlus botManager;
  private final JFrame frame;
  private final JTextField urlField;
  private final JButton loadButton;
  private final JButton startButton;

  public LoadProxiesUrlListener(
      LambdaAttackPlus botManager,
      JFrame frame,
      JTextField urlField,
      JButton loadButton,
      JButton startButton) {
    this.botManager = botManager;
    this.frame = frame;
    this.urlField = urlField;
    this.loadButton = loadButton;
    this.startButton = startButton;
  }

  @Override
  public void actionPerformed(ActionEvent event) {
    URI uri;
    try {
      uri = URI.create(urlField.getText().strip());
      if (!"https".equalsIgnoreCase(uri.getScheme())
          || uri.getHost() == null
          || uri.getUserInfo() != null) {
        throw new IllegalArgumentException("Use an HTTPS URL without embedded credentials");
      }
    } catch (IllegalArgumentException ex) {
      showError(ex.getMessage());
      return;
    }

    loadButton.setEnabled(false);
    startButton.setEnabled(false);
    botManager.getThreadPool().submit(() -> load(uri));
  }

  private void load(URI uri) {
    try {
      HttpRequest request = HttpRequest.newBuilder(uri)
          .timeout(Duration.ofSeconds(15))
          .header("Accept", "text/plain")
          .GET()
          .build();
      HttpResponse<InputStream> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofInputStream());
      try (InputStream body = response.body()) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
          throw new IOException("Proxy URL returned HTTP " + response.statusCode());
        }
        if (!"https".equalsIgnoreCase(response.uri().getScheme())) {
          throw new IOException("The proxy URL redirected to a non-HTTPS address");
        }

        byte[] content = body.readNBytes(MAX_RESPONSE_BYTES + 1);
        if (content.length > MAX_RESPONSE_BYTES) {
          throw new IOException("Proxy list is larger than 1 MB");
        }
        List<ProxySettings> proxies = ProxyListParser.parse(new String(content, StandardCharsets.UTF_8));
        botManager.setProxies(proxies);
        LambdaAttackPlus.getLogger().log(Level.INFO, "Loaded {0} proxies from HTTPS URL", proxies.size());
        SwingUtilities.invokeLater(() -> {
          loadButton.setEnabled(true);
          startButton.setEnabled(!botManager.isRunning());
          JOptionPane.showMessageDialog(frame, "Loaded " + proxies.size() + " proxies.",
              "Proxies loaded", JOptionPane.INFORMATION_MESSAGE);
        });
      }
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      finishWithError("Proxy download was interrupted");
    } catch (Exception ex) {
      LambdaAttackPlus.getLogger().log(Level.WARNING, "Could not load proxies from HTTPS URL", ex);
      finishWithError(ex.getMessage() == null ? "Could not load proxy list" : ex.getMessage());
    }
  }

  private void finishWithError(String message) {
    SwingUtilities.invokeLater(() -> {
      loadButton.setEnabled(true);
      startButton.setEnabled(!botManager.isRunning());
      JOptionPane.showMessageDialog(frame, message, "Could not load proxies",
          JOptionPane.WARNING_MESSAGE);
    });
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(frame, message, "Invalid proxy URL", JOptionPane.WARNING_MESSAGE);
  }
}
