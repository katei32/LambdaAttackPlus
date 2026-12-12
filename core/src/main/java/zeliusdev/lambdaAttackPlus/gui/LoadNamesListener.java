package zeliusdev.lambdaAttackPlus.gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.regex.Pattern;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;

public class LoadNamesListener implements ActionListener {

  private static final Pattern MINECRAFT_NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");

  private final LambdaAttackPlus botManager;

  private final JFrame frame;
  private final JFileChooser fileChooser;
  private final JButton startButton;

  public LoadNamesListener(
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
      Path namesFile = fileChooser.getSelectedFile().toPath();
      startButton.setEnabled(false);
      LambdaAttackPlus.getLogger().log(Level.INFO, "Opening names file: {0}.", namesFile.getFileName());

      botManager.getThreadPool().submit(() -> {
        try {
          List<String> names = readNames(namesFile);
          botManager.setNames(names);
          LambdaAttackPlus.getLogger().log(Level.INFO, "Loaded {0} unique names", names.size());
          SwingUtilities.invokeLater(() -> {
            startButton.setEnabled(!botManager.isRunning());
            JOptionPane.showMessageDialog(frame,
                "Loaded " + names.size() + " names.",
                "Names loaded",
                JOptionPane.INFORMATION_MESSAGE);
          });
        } catch (Exception ex) {
          LambdaAttackPlus.getLogger().log(Level.WARNING, "Could not load names file", ex);
          SwingUtilities.invokeLater(() -> {
            startButton.setEnabled(!botManager.isRunning());
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid names file",
                JOptionPane.WARNING_MESSAGE);
          });
        }
      });
    }
  }

  private static List<String> readNames(Path file) throws IOException {
    List<String> names = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

    for (int index = 0; index < lines.size(); index++) {
      String name = lines.get(index).trim();
      if (index == 0 && name.startsWith("\uFEFF")) {
        name = name.substring(1).trim();
      }
      if (name.isEmpty() || name.startsWith("#")) {
        continue;
      }
      if (!MINECRAFT_NAME.matcher(name).matches()) {
        throw new IOException("Invalid Minecraft name at line " + (index + 1)
            + ": " + name + " (use 3–16 letters, numbers, or underscores)");
      }
      if (seen.add(name.toLowerCase(Locale.ROOT))) {
        names.add(name);
        if (names.size() > 1000) {
          throw new IOException("The names file contains more than 1,000 unique names");
        }
      }
    }

    if (names.isEmpty()) {
      throw new IOException("The names file contains no valid names");
    }
    return List.copyOf(names);
  }
}
