package zeliusdev.lambdaAttackPlus.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.net.URI;
import java.util.Arrays;
import java.util.Comparator;
import java.util.logging.Level;

import javax.swing.BorderFactory;
import javax.swing.Icon;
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
import javax.swing.filechooser.FileNameExtensionFilter;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;

import zeliusdev.lambdaAttackPlus.GameVersion;
import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;
import zeliusdev.lambdaAttackPlus.Options;
import zeliusdev.lambdaAttackPlus.loggin.LogHandler;

public class MainGui {

  private static final String REPOSITORY_URL = "https://git.zelius.top/Lambda/LambdaAttackPlus";

  private static final Color BACKGROUND = new Color(18, 18, 21);
  private static final Color PANEL_BACKGROUND = new Color(24, 24, 29);
  private static final Color FIELD_BACKGROUND = new Color(32, 32, 39);

  private static final Color TEXT_PRIMARY = new Color(238, 238, 243);
  private static final Color TEXT_SECONDARY = new Color(145, 145, 158);
  private static final Color BORDER = new Color(48, 48, 57);

  private static final Color START_COLOR = new Color(39, 145, 91);
  private static final Color STOP_COLOR = new Color(55, 55, 64);
  private static final Color BUTTON_COLOR = new Color(38, 38, 46);
  private static final Color BUTTON_HOVER = new Color(52, 52, 62);

  private static final Color LOG_BACKGROUND = new Color(13, 14, 17);
  private static final Color LOG_TEXT = new Color(190, 220, 200);

  private static final Font UI_FONT = createFont("Inter", Font.PLAIN, 14);
  private static final Font UI_FONT_SMALL = createFont("Inter", Font.PLAIN, 12);
  private static final Font UI_FONT_BOLD = createFont("Inter", Font.BOLD, 13);
  private static final Font UI_FONT_TITLE = createFont("Inter", Font.BOLD, 23);
  private static final Font LOG_FONT = createFont("JetBrains Mono", Font.PLAIN, 12);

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
    frame.setResizable(true);
    frame.setMinimumSize(new Dimension(760, 650));
    frame.setBackground(BACKGROUND);
    frame.setContentPane(createMainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    LambdaAttackPlus.getLogger().info("Starting program");
  }

  private JPanel createMainPanel() {
    JPanel mainPanel = new JPanel(new BorderLayout(0, 18));
    mainPanel.setBackground(BACKGROUND);
    mainPanel.setBorder(new EmptyBorder(24, 26, 16, 26));

    mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

    JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
    centerPanel.setOpaque(false);
    centerPanel.add(createConfigPanel(), BorderLayout.NORTH);
    centerPanel.add(createActionPanel(), BorderLayout.CENTER);

    mainPanel.add(centerPanel, BorderLayout.CENTER);
    mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

    return mainPanel;
  }

  private JPanel createHeaderPanel() {
    JPanel header = new JPanel(new BorderLayout());
    header.setOpaque(false);
    header.setBorder(new EmptyBorder(0, 2, 2, 2));

    JPanel titlePanel = new JPanel(new GridBagLayout());
    titlePanel.setOpaque(false);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.weightx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel title = new JLabel(LambdaAttackPlus.getProjectName());
    title.setFont(UI_FONT_TITLE);
    title.setForeground(TEXT_PRIMARY);
    titlePanel.add(title, gbc);

    gbc.gridy = 1;
    JLabel subtitle = new JLabel("Bot attack tool");
    subtitle.setFont(UI_FONT_SMALL);
    subtitle.setForeground(TEXT_SECONDARY);
    titlePanel.add(subtitle, gbc);

    header.add(titlePanel, BorderLayout.CENTER);
    return header;
  }

  private JPanel createConfigPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(PANEL_BACKGROUND);
    panel.setBorder(new EmptyBorder(16, 18, 17, 18));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(7, 8, 7, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;

    addSectionLabel(panel, "CONNECTION", gbc, 0, 0, 4);

    addFieldLabel(panel, "Host", gbc, 0, 1);
    hostInput = createStyledTextField("127.0.0.1", 15);
    addComponent(panel, hostInput, gbc, 1, 1, 1.0);

    addFieldLabel(panel, "Port", gbc, 2, 1);
    portInput = createStyledTextField("25565", 7);
    addComponent(panel, portInput, gbc, 3, 1, 0.45);

    addSectionLabel(panel, "OPTIONS", gbc, 0, 2, 4);

    addFieldLabel(panel, "Delay (ms)", gbc, 0, 3);
    delaySpinner = createStyledSpinner(1000, 0, 10000, 100);
    addComponent(panel, delaySpinner, gbc, 1, 3, 1.0);

    addFieldLabel(panel, "Amount", gbc, 2, 3);
    amountSpinner = createStyledSpinner(20, 1, 1000, 1);
    addComponent(panel, amountSpinner, gbc, 3, 3, 0.45);

    addFieldLabel(panel, "Auto Register", gbc, 0, 4);
    autoRegisterCheck = createStyledCheckBox();
    addComponent(panel, autoRegisterCheck, gbc, 1, 4, 1.0);

    addFieldLabel(panel, "Version", gbc, 2, 4);
    versionBox = createStyledComboBox();
    Arrays.stream(GameVersion.values())
        .sorted(Comparator.reverseOrder())
        .map(GameVersion::getVersion)
        .forEach(versionBox::addItem);
    addComponent(panel, versionBox, gbc, 3, 4, 0.45);

    addFieldLabel(panel, "Name Format", gbc, 0, 5);
    nameFormatField = createStyledTextField("Bot-%d", 15);
    addComponent(panel, nameFormatField, gbc, 1, 5, 1.0);

    addFieldLabel(panel, "Message", gbc, 2, 5);
    spamMessageField = createStyledTextField("LambdaAttackPlus on Top!", 20);
    addComponent(panel, spamMessageField, gbc, 3, 5, 0.45);

    return panel;
  }

  private JPanel createActionPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setOpaque(false);
    panel.setBorder(new EmptyBorder(0, 0, 0, 0));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(0, 5, 0, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;

    JButton startButton = createStyledButton("Start", START_COLOR, true);
    JButton stopButton = createStyledButton("Stop", STOP_COLOR, false);
    JButton loadNamesButton = createStyledButton("Load Names", BUTTON_COLOR, false);
    JButton loadProxiesButton = createStyledButton("Load Proxies", BUTTON_COLOR, false);

    JFileChooser fileChooser = new JFileChooser();
    fileChooser.addChoosableFileFilter(
        new FileNameExtensionFilter("Text Files (*.txt)", "txt"));

    loadNamesButton.addActionListener(
        new LoadNamesListener(botManager, frame, fileChooser));

    loadProxiesButton.addActionListener(
        new LoadProxiesListener(botManager, frame, fileChooser));

    gbc.gridy = 0;

    gbc.gridx = 0;
    panel.add(startButton, gbc);

    gbc.gridx = 1;
    panel.add(stopButton, gbc);

    gbc.gridy = 1;
    gbc.insets = new Insets(10, 5, 0, 5);

    gbc.gridx = 0;
    panel.add(loadNamesButton, gbc);

    gbc.gridx = 1;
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
            GameVersion.findByName((String) versionBox.getSelectedItem()),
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
        LambdaAttackPlus.getLogger().warning("Invalid port number");
      }
    });

    stopButton.addActionListener(action -> botManager.stop());

    return panel;
  }

  private JPanel createBottomPanel() {
    JPanel bottomPanel = new JPanel(new BorderLayout(0, 12));
    bottomPanel.setOpaque(false);

    bottomPanel.add(createLogPanel(), BorderLayout.CENTER);
    bottomPanel.add(createFooterPanel(), BorderLayout.SOUTH);

    return bottomPanel;
  }

  private JScrollPane createLogPanel() {
    JTextArea logArea = new JTextArea(10, 60);
    logArea.setEditable(false);
    logArea.setLineWrap(true);
    logArea.setWrapStyleWord(true);
    logArea.setBackground(LOG_BACKGROUND);
    logArea.setForeground(LOG_TEXT);
    logArea.setCaretColor(TEXT_PRIMARY);
    logArea.setFont(LOG_FONT);
    logArea.setBorder(new EmptyBorder(12, 14, 12, 14));

    JScrollPane logPane = new JScrollPane(logArea);
    logPane.setPreferredSize(new Dimension(730, 210));
    logPane.setBorder(
        BorderFactory.createLineBorder(BORDER, 1, true));
    logPane.setBackground(LOG_BACKGROUND);
    logPane.getViewport().setBackground(LOG_BACKGROUND);
    logPane.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    logPane.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    logPane.getVerticalScrollBar().setUnitIncrement(12);

    LambdaAttackPlus.getLogger().addHandler(new LogHandler(logArea));

    return logPane;
  }

  private JPanel createFooterPanel() {
    JPanel footer = new JPanel(new BorderLayout());
    footer.setOpaque(false);
    footer.setBorder(new EmptyBorder(2, 2, 0, 2));

    JLabel repositoryLink = new JLabel(
        "git.zelius.top/Lambda/LambdaAttackPlus",
        new GitIcon(),
        SwingConstants.LEFT);

    repositoryLink.setFont(UI_FONT_SMALL);
    repositoryLink.setForeground(TEXT_SECONDARY);
    repositoryLink.setIconTextGap(8);
    repositoryLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    repositoryLink.setToolTipText(REPOSITORY_URL);

    repositoryLink.addMouseListener(new java.awt.event.MouseAdapter() {
      @Override
      public void mouseEntered(java.awt.event.MouseEvent event) {
        repositoryLink.setForeground(TEXT_PRIMARY);
      }

      @Override
      public void mouseExited(java.awt.event.MouseEvent event) {
        repositoryLink.setForeground(TEXT_SECONDARY);
      }

      @Override
      public void mouseClicked(java.awt.event.MouseEvent event) {
        openRepository();
      }
    });

    footer.add(repositoryLink, BorderLayout.WEST);
    return footer;
  }

  private void openRepository() {
    try {
      if (Desktop.isDesktopSupported()) {
        Desktop.getDesktop().browse(URI.create(REPOSITORY_URL));
      } else {
        LambdaAttackPlus.getLogger().warning(
            "Desktop browsing is not supported on this system");
      }
    } catch (Exception ex) {
      LambdaAttackPlus.getLogger().log(
          Level.WARNING,
          "Could not open repository URL",
          ex);
    }
  }

  private void addSectionLabel(
      JPanel panel,
      String text,
      GridBagConstraints gbc,
      int x,
      int y,
      int width) {

    JLabel label = new JLabel(text);
    label.setFont(createFont("Inter", Font.BOLD, 10));
    label.setForeground(TEXT_SECONDARY);

    gbc.gridx = x;
    gbc.gridy = y;
    gbc.gridwidth = width;
    gbc.weightx = 1;
    gbc.insets = new Insets(y == 0 ? 0 : 12, 8, 2, 8);
    panel.add(label, gbc);
    gbc.gridwidth = 1;
  }

  private void addFieldLabel(
      JPanel panel,
      String text,
      GridBagConstraints gbc,
      int x,
      int y) {

    gbc.gridx = x;
    gbc.gridy = y;
    gbc.weightx = 0;
    gbc.insets = new Insets(6, 8, 6, 8);
    panel.add(createStyledLabel(text), gbc);
  }

  private void addComponent(
      JPanel panel,
      java.awt.Component component,
      GridBagConstraints gbc,
      int x,
      int y,
      double weight) {

    gbc.gridx = x;
    gbc.gridy = y;
    gbc.weightx = weight;
    gbc.insets = new Insets(6, 8, 6, 8);
    panel.add(component, gbc);
  }

  private JLabel createStyledLabel(String text) {
    JLabel label = new JLabel(text);
    label.setForeground(TEXT_SECONDARY);
    label.setFont(UI_FONT_SMALL);
    label.setHorizontalAlignment(SwingConstants.LEFT);
    return label;
  }

  private JTextField createStyledTextField(String text, int columns) {
    JTextField field = new JTextField(text, columns);
    field.setBackground(FIELD_BACKGROUND);
    field.setForeground(TEXT_PRIMARY);
    field.setCaretColor(TEXT_PRIMARY);
    field.setFont(UI_FONT);
    field.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
    return field;
  }

  private JSpinner createStyledSpinner(
      int value,
      int min,
      int max,
      int step) {

    JSpinner spinner = new JSpinner(
        new SpinnerNumberModel(value, min, max, step));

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
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));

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
        BorderFactory.createLineBorder(BORDER, 1, true));
    comboBox.setFocusable(false);
    return comboBox;
  }

  private JButton createStyledButton(
      String text,
      Color baseColor,
      boolean primary) {

    JButton button = new JButton(text);
    button.setFont(UI_FONT_BOLD);
    button.setForeground(TEXT_PRIMARY);
    button.setBackground(baseColor);
    button.setFocusPainted(false);
    button.setFocusable(false);
    button.setOpaque(true);
    button.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                primary ? baseColor : BORDER,
                1,
                true),
            BorderFactory.createEmptyBorder(10, 18, 10, 18)));

    Color hoverColor = primary
        ? new Color(48, 164, 105)
        : BUTTON_HOVER;

    button.addMouseListener(new java.awt.event.MouseAdapter() {
      @Override
      public void mouseEntered(java.awt.event.MouseEvent event) {
        button.setBackground(hoverColor);
      }

      @Override
      public void mouseExited(java.awt.event.MouseEvent event) {
        button.setBackground(baseColor);
      }
    });

    return button;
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
        return new Font(font, style, size);
      }
    }

    return new Font("SansSerif", style, size);
  }

  private void setLookAndFeel() {
    try {
      try {
        UIManager.setLookAndFeel(new FlatMacDarkLaf());
      } catch (Exception ignored) {
        UIManager.setLookAndFeel(new FlatDarkLaf());
      }

      UIManager.put("Component.arc", 10);
      UIManager.put("Button.arc", 10);
      UIManager.put("TextComponent.arc", 8);
      UIManager.put("ProgressBar.arc", 10);
      UIManager.put("ScrollBar.thumbArc", 10);
      UIManager.put("ScrollBar.width", 10);
      UIManager.put("Component.focusWidth", 1);
      UIManager.put("Button.focusWidth", 0);
      UIManager.put(
          "TextField.padding",
          new Insets(7, 10, 7, 10));
      UIManager.put(
          "Button.padding",
          new Insets(10, 18, 10, 18));

      UIManager.put("Panel.background", PANEL_BACKGROUND);
      UIManager.put("TextField.background", FIELD_BACKGROUND);
      UIManager.put("TextField.foreground", TEXT_PRIMARY);
      UIManager.put("ComboBox.background", FIELD_BACKGROUND);
      UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
      UIManager.put("CheckBox.background", PANEL_BACKGROUND);
      UIManager.put("CheckBox.foreground", TEXT_PRIMARY);
      UIManager.put("ScrollBar.thumb", new Color(65, 65, 72));
      UIManager.put("ScrollBar.track", LOG_BACKGROUND);

    } catch (UnsupportedLookAndFeelException ex) {
      LambdaAttackPlus.getLogger().log(
          Level.SEVERE,
          "Could not initialize Look & Feel",
          ex);
    }
  }

  /**
   * Small vector recreation of the Git logo, drawn without external assets.
   */
  private static class GitIcon implements Icon {

    private static final Color GIT_ORANGE = new Color(240, 80, 50);

    @Override
    public int getIconWidth() {
      return 18;
    }

    @Override
    public int getIconHeight() {
      return 18;
    }

    @Override
    public void paintIcon(
        java.awt.Component component,
        Graphics graphics,
        int x,
        int y) {

      Graphics2D g2 = (Graphics2D) graphics.create();
      g2.setRenderingHint(
          RenderingHints.KEY_ANTIALIASING,
          RenderingHints.VALUE_ANTIALIAS_ON);

      g2.translate(x + 9, y + 9);
      g2.rotate(Math.PI / 4);

      g2.setColor(GIT_ORANGE);
      g2.fillRoundRect(-6, -6, 12, 12, 2, 2);

      g2.setColor(Color.WHITE);
      g2.setStroke(new java.awt.BasicStroke(1.4f));
      g2.drawLine(-2, -3, 2, 3);
      g2.drawLine(-2, -3, 2, -3);

      g2.fillOval(-4, -5, 4, 4);
      g2.fillOval(0, 1, 4, 4);
      g2.fillOval(0, -5, 4, 4);

      g2.dispose();
    }
  }
}
