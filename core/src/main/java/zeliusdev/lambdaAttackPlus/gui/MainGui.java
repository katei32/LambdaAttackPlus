package zeliusdev.lambdaAttackPlus.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.logging.Level;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;

import zeliusdev.lambdaAttackPlus.GameVersion;
import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;
import zeliusdev.lambdaAttackPlus.Options;
import zeliusdev.lambdaAttackPlus.loggin.LogHandler;

public class MainGui {

  private static final Color BACKGROUND = new Color(18, 18, 21);
  private static final Color PANEL_BACKGROUND = new Color(24, 24, 28);
  private static final Color FIELD_BACKGROUND = new Color(31, 31, 36);

  private static final Color TEXT_PRIMARY = new Color(235, 235, 240);
  private static final Color TEXT_SECONDARY = new Color(160, 160, 170);

  private static final Color BORDER = new Color(48, 48, 55);
  private static final Color BORDER_HOVER = new Color(70, 70, 80);

  private static final Color ACCENT = new Color(90, 140, 255);

  private static final Color START_COLOR = new Color(45, 170, 95);
  private static final Color STOP_COLOR = new Color(200, 70, 70);

  private static final Color LOAD_NAMES_COLOR = new Color(70, 125, 210);
  private static final Color LOAD_PROXIES_COLOR = new Color(135, 90, 190);

  private static final Color LOG_BACKGROUND = new Color(13, 14, 17);
  private static final Color LOG_TEXT = new Color(190, 220, 200);

  private static final Font UI_FONT = createFont("Inter", Font.PLAIN, 14);

  private static final Font UI_FONT_SMALL = createFont("Inter", Font.PLAIN, 13);

  private static final Font UI_FONT_BOLD = createFont("Inter", Font.BOLD, 14);

  private static final Font UI_FONT_TITLE = createFont("Inter", Font.BOLD, 15);

  private static final Font LOG_FONT = createFont("JetBrains Mono", Font.PLAIN, 13);

  private final JFrame frame = new JFrame(LambdaAttackPlus.getProjectName());

  private final LambdaAttackPlus botManager;

  private JTextField hostInput;
  private JTextField portInput;

  private JSpinner delaySpinner;
  private JSpinner amountSpinner;

  private JTextField nameFormatField;
  private JTextField spamMessageField;

  private JComboBox<String> versionBox;

  private JCheckBox autoRegisterCheck;

  public MainGui(LambdaAttackPlus botManager) {
    this.botManager = botManager;

    setLookAndFeel();

    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.setResizable(false);
    frame.setBackground(BACKGROUND);

    JPanel mainPanel = createMainPanel();

    frame.setContentPane(mainPanel);
    frame.pack();

    frame.setMinimumSize(new Dimension(780, 650));

    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    LambdaAttackPlus.getLogger().info("Starting program");
  }

  private JPanel createMainPanel() {

    JPanel mainPanel = new JPanel(new BorderLayout(0, 16));

    mainPanel.setBackground(BACKGROUND);

    mainPanel.setBorder(
        new EmptyBorder(22, 24, 22, 24));

    JPanel configurationPanel = createConfigPanel();
    JPanel actionPanel = createActionPanel();
    JScrollPane logPanel = createLogPanel();

    mainPanel.add(configurationPanel, BorderLayout.NORTH);
    mainPanel.add(actionPanel, BorderLayout.CENTER);
    mainPanel.add(logPanel, BorderLayout.SOUTH);

    return mainPanel;
  }

  private JPanel createConfigPanel() {

    JPanel panel = new JPanel(new GridBagLayout());

    panel.setBackground(PANEL_BACKGROUND);

    panel.setBorder(
        createSectionBorder("Configuration"));

    GridBagConstraints gbc = new GridBagConstraints();

    gbc.insets = new Insets(7, 10, 7, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;

    gbc.gridy = 0;

    gbc.gridx = 0;
    gbc.weightx = 0;

    panel.add(
        createStyledLabel("Host"),
        gbc);

    gbc.gridx = 1;
    gbc.weightx = 1;

    hostInput = createStyledTextField(
        "127.0.0.1",
        15);

    panel.add(hostInput, gbc);

    gbc.gridx = 2;
    gbc.weightx = 0;

    panel.add(
        createStyledLabel("Port"),
        gbc);

    gbc.gridx = 3;
    gbc.weightx = 0.45;

    portInput = createStyledTextField(
        "25565",
        7);

    panel.add(portInput, gbc);

    gbc.gridy = 1;

    gbc.gridx = 0;
    gbc.weightx = 0;

    panel.add(
        createStyledLabel("Delay (ms)"),
        gbc);

    gbc.gridx = 1;
    gbc.weightx = 1;

    delaySpinner = createStyledSpinner(
        1000,
        0,
        10000,
        100);

    panel.add(delaySpinner, gbc);

    gbc.gridx = 2;
    gbc.weightx = 0;

    panel.add(
        createStyledLabel("Amount"),
        gbc);

    gbc.gridx = 3;
    gbc.weightx = 0.45;

    amountSpinner = createStyledSpinner(
        20,
        1,
        1000,
        1);

    panel.add(amountSpinner, gbc);

    gbc.gridy = 2;

    gbc.gridx = 0;
    gbc.weightx = 0;

    panel.add(
        createStyledLabel("Auto Register"),
        gbc);

    gbc.gridx = 1;
    gbc.weightx = 1;

    autoRegisterCheck = createStyledCheckBox();

    panel.add(
        autoRegisterCheck,
        gbc);

    gbc.gridx = 2;
    gbc.weightx = 0;

    panel.add(
        createStyledLabel("Version"),
        gbc);

    gbc.gridx = 3;
    gbc.weightx = 0.45;

    versionBox = createStyledComboBox();

    Arrays.stream(GameVersion.values())
        .sorted(Comparator.reverseOrder())
        .map(GameVersion::getVersion)
        .forEach(versionBox::addItem);

    panel.add(versionBox, gbc);

    gbc.gridy = 3;

    gbc.gridx = 0;
    gbc.weightx = 0;

    panel.add(
        createStyledLabel("Name Format"),
        gbc);

    gbc.gridx = 1;
    gbc.weightx = 1;

    nameFormatField = createStyledTextField(
        "Bot-%d",
        15);

    panel.add(nameFormatField, gbc);

    gbc.gridx = 2;
    gbc.weightx = 0;

    panel.add(
        createStyledLabel("Message"),
        gbc);

    gbc.gridx = 3;
    gbc.weightx = 0.45;

    spamMessageField = createStyledTextField(
        "LambdaAttackPlus on Top!",
        20);

    panel.add(spamMessageField, gbc);

    return panel;
  }

  private JPanel createActionPanel() {

    JPanel panel = new JPanel(new GridBagLayout());

    panel.setBackground(PANEL_BACKGROUND);

    panel.setBorder(
        createSectionBorder("Controls"));

    GridBagConstraints gbc = new GridBagConstraints();

    gbc.insets = new Insets(14, 10, 14, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;

    JButton startButton = createStyledButton(
        "Start",
        START_COLOR);

    JButton stopButton = createStyledButton(
        "Stop",
        STOP_COLOR);

    JButton loadNamesButton = createStyledButton(
        "Load Names",
        LOAD_NAMES_COLOR);

    JButton loadProxiesButton = createStyledButton(
        "Load Proxies",
        LOAD_PROXIES_COLOR);

    JFileChooser fileChooser = new JFileChooser();

    fileChooser.addChoosableFileFilter(
        new FileNameExtensionFilter(
            "Text Files (*.txt)",
            "txt"));

    loadNamesButton.addActionListener(
        new LoadNamesListener(
            botManager,
            frame,
            fileChooser));

    loadProxiesButton.addActionListener(
        new LoadProxiesListener(
            botManager,
            frame,
            fileChooser));

    gbc.gridy = 0;

    gbc.gridx = 0;
    panel.add(startButton, gbc);

    gbc.gridx = 1;
    panel.add(stopButton, gbc);

    gbc.gridx = 2;
    panel.add(loadNamesButton, gbc);

    gbc.gridx = 3;
    panel.add(loadProxiesButton, gbc);

    startButton.addActionListener(action -> {

      if (hostInput == null || portInput == null) {

        LambdaAttackPlus.getLogger().warning(
            "UI components not properly initialized");

        return;
      }

      try {

        Options options = new Options(
            hostInput.getText(),
            Integer.parseInt(portInput.getText()),
            (int) amountSpinner.getValue(),
            (int) delaySpinner.getValue(),
            nameFormatField.getText(),
            GameVersion.findByName(
                (String) versionBox.getSelectedItem()),
            autoRegisterCheck.isSelected(),
            spamMessageField.getText());

        botManager.getThreadPool().submit(() -> {

          try {

            botManager.start(options);

          } catch (Exception ex) {

            LambdaAttackPlus.getLogger().log(
                Level.INFO,
                ex.getMessage(),
                ex);
          }
        });

      } catch (NumberFormatException ex) {

        LambdaAttackPlus.getLogger().warning(
            "Invalid port number");
      }
    });

    stopButton.addActionListener(
        action -> botManager.stop());

    return panel;
  }

  private JScrollPane createLogPanel() {

    JTextArea logArea = new JTextArea(
        10,
        60);

    logArea.setEditable(false);
    logArea.setLineWrap(true);
    logArea.setWrapStyleWord(true);

    logArea.setBackground(LOG_BACKGROUND);
    logArea.setForeground(LOG_TEXT);
    logArea.setCaretColor(TEXT_PRIMARY);

    logArea.setFont(LOG_FONT);

    logArea.setBorder(
        new EmptyBorder(
            12,
            14,
            12,
            14));

    JScrollPane logPane = new JScrollPane(logArea);

    logPane.setPreferredSize(
        new Dimension(
            730,
            220));

    logPane.setBorder(
        createSectionBorder("Log Output"));

    logPane.setBackground(PANEL_BACKGROUND);

    logPane.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

    logPane.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

    logPane.getVerticalScrollBar()
        .setUnitIncrement(12);

    LambdaAttackPlus.getLogger()
        .addHandler(
            new LogHandler(logArea));

    return logPane;
  }

  private JLabel createStyledLabel(String text) {

    JLabel label = new JLabel(text);

    label.setForeground(TEXT_SECONDARY);
    label.setFont(UI_FONT_SMALL);

    label.setHorizontalAlignment(
        SwingConstants.LEFT);

    return label;
  }

  private JTextField createStyledTextField(
      String text,
      int columns) {

    JTextField field = new JTextField(text, columns);

    field.setBackground(FIELD_BACKGROUND);
    field.setForeground(TEXT_PRIMARY);
    field.setCaretColor(TEXT_PRIMARY);

    field.setFont(UI_FONT);

    field.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                BORDER,
                1,
                true),
            BorderFactory.createEmptyBorder(
                7,
                10,
                7,
                10)));

    return field;
  }

  private JSpinner createStyledSpinner(
      int value,
      int min,
      int max,
      int step) {

    JSpinner spinner = new JSpinner(
        new SpinnerNumberModel(
            value,
            min,
            max,
            step));

    spinner.setFont(UI_FONT);

    spinner.setBackground(FIELD_BACKGROUND);
    spinner.setForeground(TEXT_PRIMARY);

    JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();

    JTextField textField = editor.getTextField();

    textField.setBackground(FIELD_BACKGROUND);
    textField.setForeground(TEXT_PRIMARY);
    textField.setCaretColor(TEXT_PRIMARY);

    textField.setFont(UI_FONT);

    textField.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                BORDER,
                1,
                true),
            BorderFactory.createEmptyBorder(
                6,
                8,
                6,
                8)));

    return spinner;
  }

  private JCheckBox createStyledCheckBox() {

    JCheckBox checkBox = new JCheckBox();

    checkBox.setBackground(PANEL_BACKGROUND);
    checkBox.setForeground(TEXT_PRIMARY);

    checkBox.setFont(UI_FONT);

    checkBox.setFocusPainted(false);

    return checkBox;
  }

  private JComboBox<String> createStyledComboBox() {

    JComboBox<String> comboBox = new JComboBox<>();

    comboBox.setBackground(FIELD_BACKGROUND);
    comboBox.setForeground(TEXT_PRIMARY);

    comboBox.setFont(UI_FONT);

    comboBox.setBorder(
        BorderFactory.createLineBorder(
            BORDER,
            1,
            true));

    comboBox.setFocusable(false);

    return comboBox;
  }

  private JButton createStyledButton(
      String text,
      Color baseColor) {

    JButton button = new JButton(text);

    button.setFont(UI_FONT_BOLD);

    button.setForeground(Color.WHITE);
    button.setBackground(baseColor);

    button.setFocusPainted(false);
    button.setFocusable(false);

    button.setOpaque(true);

    button.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                baseColor.darker(),
                1,
                true),
            BorderFactory.createEmptyBorder(
                11,
                22,
                11,
                22)));

    button.addMouseListener(
        new java.awt.event.MouseAdapter() {

          @Override
          public void mouseEntered(
              java.awt.event.MouseEvent evt) {

            button.setBackground(
                brighten(baseColor, 1.12f));

            button.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        BORDER_HOVER,
                        1,
                        true),
                    BorderFactory.createEmptyBorder(
                        11,
                        22,
                        11,
                        22)));
          }

          @Override
          public void mouseExited(
              java.awt.event.MouseEvent evt) {

            button.setBackground(baseColor);

            button.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        baseColor.darker(),
                        1,
                        true),
                    BorderFactory.createEmptyBorder(
                        11,
                        22,
                        11,
                        22)));
          }
        });

    return button;
  }

  private TitledBorder createSectionBorder(
      String title) {

    return BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(
            BORDER,
            1,
            true),
        title,
        TitledBorder.LEFT,
        TitledBorder.TOP,
        UI_FONT_TITLE,
        TEXT_PRIMARY);
  }

  private static Font createFont(
      String preferredFont,
      int style,
      int size) {

    String[] availableFonts = GraphicsEnvironment
        .getLocalGraphicsEnvironment()
        .getAvailableFontFamilyNames();

    for (String font : availableFonts) {

      if (font.equalsIgnoreCase(preferredFont)) {

        return new Font(
            font,
            style,
            size);
      }
    }

    return new Font(
        "SansSerif",
        style,
        size);
  }

  private static Color brighten(
      Color color,
      float factor) {

    int red = Math.min(
        255,
        (int) (color.getRed() * factor));

    int green = Math.min(
        255,
        (int) (color.getGreen() * factor));

    int blue = Math.min(
        255,
        (int) (color.getBlue() * factor));

    return new Color(
        red,
        green,
        blue);
  }

  private void setLookAndFeel() {

    try {

      try {

        UIManager.setLookAndFeel(
            new FlatMacDarkLaf());

      } catch (Exception ignored) {

        UIManager.setLookAndFeel(
            new FlatDarkLaf());
      }

      UIManager.put(
          "Component.arc",
          10);

      UIManager.put(
          "Button.arc",
          10);

      UIManager.put(
          "TextComponent.arc",
          8);

      UIManager.put(
          "ProgressBar.arc",
          10);

      UIManager.put(
          "ScrollBar.thumbArc",
          10);

      UIManager.put(
          "ScrollBar.width",
          10);

      UIManager.put(
          "Component.focusWidth",
          1);

      UIManager.put(
          "Button.focusWidth",
          0);

      UIManager.put(
          "TextField.padding",
          new Insets(
              7,
              10,
              7,
              10));

      UIManager.put(
          "Button.padding",
          new Insets(
              10,
              20,
              10,
              20));

      UIManager.put(
          "Panel.background",
          PANEL_BACKGROUND);

      UIManager.put(
          "TextField.background",
          FIELD_BACKGROUND);

      UIManager.put(
          "TextField.foreground",
          TEXT_PRIMARY);

      UIManager.put(
          "ComboBox.background",
          FIELD_BACKGROUND);

      UIManager.put(
          "ComboBox.foreground",
          TEXT_PRIMARY);

      UIManager.put(
          "CheckBox.background",
          PANEL_BACKGROUND);

      UIManager.put(
          "CheckBox.foreground",
          TEXT_PRIMARY);

      UIManager.put(
          "ScrollBar.thumb",
          new Color(65, 65, 72));

      UIManager.put(
          "ScrollBar.track",
          LOG_BACKGROUND);

    } catch (UnsupportedLookAndFeelException ex) {

      LambdaAttackPlus.getLogger().log(
          Level.SEVERE,
          "Could not initialize Look & Feel",
          ex);
    }
  }
}
