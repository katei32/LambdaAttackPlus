package zeliusdev.lambdaAttackPlus.loggin;

import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class LogHandler extends Handler {

  private static final int MAX_LOG_CHARACTERS = 200_000;

  private final JTextArea logArea;
  private final Formatter formatter = new LogFormatter();

  public LogHandler(JTextArea logArea) {
    this.logArea = logArea;
  }

  @Override
  public void publish(LogRecord record) {
    if (!isLoggable(record)) {
      return;
    }
    String formatted = formatter.format(record);
    SwingUtilities.invokeLater(() -> {
      logArea.append(formatted);
      int excess = logArea.getDocument().getLength() - MAX_LOG_CHARACTERS;
      if (excess > 0) {
        try {
          logArea.getDocument().remove(0, excess);
        } catch (javax.swing.text.BadLocationException ignored) {
          // The document may have changed between measuring and trimming.
        }
      }
      logArea.setCaretPosition(logArea.getDocument().getLength());
    });
  }

  @Override
  public void flush() {
    // do nothing
  }

  @Override
  public void close() throws SecurityException {
    // do nothing
  }
}
