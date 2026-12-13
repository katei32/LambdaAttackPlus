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
import java.util.logging.Level;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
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
import zeliusdev.lambdaAttackPlus.AuthMode;
import zeliusdev.lambdaAttackPlus.LambdaAttackPlus;
import zeliusdev.lambdaAttackPlus.Options;
import zeliusdev.lambdaAttackPlus.loggin.LogHandler;

public class MainGui {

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
  private JSpinner messageIntervalSpinner;
  private JTextField nameFormatField;
  private JTextArea spamMessagesArea;
  private JTextField proxyUrlInput;
  private JSpinner proxyConnectIntervalSpinner;
  private JComboBox<String> versionBox;
  private JComboBox<String> authModeBox;
  private JCheckBox autoRegisterCheck;
  private JCheckBox randomSuffixCheck;
  private JCheckBox firstMessageCooldownCheck;
  private JCheckBox shuffleAccountsCheck;
  private JCheckBox shuffleProxiesCheck;
  private int botsPerProxy = 5;
  private JButton startButton;
  private JButton stopButton;
  private JTextField sayInput;
  private JButton sayButton;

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

    JPanel actionPanel = createActionPanel();
    javax.swing.JTabbedPane tabs = new javax.swing.JTabbedPane();
    tabs.addTab("Config", createSettingsScrollPane(createConfigPanel()));
    tabs.addTab("Chat", createSettingsScrollPane(createChatSettingsPanel()));
    tabs.addTab("Proxy Assignment", createSettingsScrollPane(createProxyAssignmentPanel()));
    tabs.addTab("Consola", createConsolePanel());
    mainPanel.add(tabs, BorderLayout.CENTER);
    mainPanel.add(actionPanel, BorderLayout.SOUTH);

    return mainPanel;
  }

  private JScrollPane createSettingsScrollPane(JPanel content) {
    JScrollPane scrollPane = new JScrollPane(content);
    scrollPane.setBorder(null);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scrollPane.getViewport().setBackground(PANEL_BACKGROUND);
    return scrollPane;
  }

  private JPanel createHeaderPanel() {
    JPanel header = new JPanel(new BorderLayout(14, 0));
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
    JLabel subtitle = new JLabel("Controlled server connection testing");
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
    delaySpinner = createStyledSpinner(250, 0, 10000, 50);
    delaySpinner.setToolTipText("Milliseconds between connection attempts; 250 ms starts about four bots per second");
    addComponent(panel, delaySpinner, gbc, 1, 3, 1.0);

    addFieldLabel(panel, "Amount", gbc, 2, 3);
    amountSpinner = createStyledSpinner(20, 1, 1000, 1);
    addComponent(panel, amountSpinner, gbc, 3, 3, 0.45);

    addFieldLabel(panel, "Auto Register", gbc, 0, 4);
    autoRegisterCheck = createStyledCheckBox();
    autoRegisterCheck.setToolTipText(
        "Automatically answer AuthMe/nLogin login and registration prompts with the configured test password");
    addComponent(panel, autoRegisterCheck, gbc, 1, 4, 1.0);

    addFieldLabel(panel, "Version", gbc, 2, 4);
    versionBox = createStyledComboBox();
    Arrays.stream(GameVersion.values())
        .sorted((left, right) -> compareVersions(right.getVersion(), left.getVersion()))
        .map(GameVersion::getVersion)
        .forEach(versionBox::addItem);
    versionBox.setSelectedItem(GameVersion.VERSION_26_3.getVersion());
    addComponent(panel, versionBox, gbc, 3, 4, 0.45);

    addFieldLabel(panel, "Auth method", gbc, 0, 5);
    authModeBox = createStyledComboBox();
    authModeBox.addItem("Chat: /register + /login");
    authModeBox.addItem("UI: login/register form");
    authModeBox.addItem("Chat + click No for premium prompt");
    authModeBox.setToolTipText("Choose the authentication flow used after joining");
    addComponent(panel, authModeBox, gbc, 1, 5, 1.0);

    addFieldLabel(panel, "Name Format", gbc, 0, 6);
    nameFormatField = createStyledTextField("Bot_%d", 15);
    addComponent(panel, nameFormatField, gbc, 1, 6, 1.0);

    addFieldLabel(panel, "Shuffle accounts", gbc, 0, 7);
    shuffleAccountsCheck = createStyledCheckBox();
    shuffleAccountsCheck.setSelected(false);
    shuffleAccountsCheck.setToolTipText("Randomize the order of account names before connecting");
    addComponent(panel, shuffleAccountsCheck, gbc, 1, 7, 0.35);

    return panel;
  }

  private JPanel createProxyAssignmentPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(PANEL_BACKGROUND);
    panel.setBorder(new EmptyBorder(18, 20, 20, 20));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 8, 8, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;

    addSectionLabel(panel, "PROXY SOURCE", gbc, 0, 0, 3);
    addFieldLabel(panel, "Proxy list URL", gbc, 0, 1);
    proxyUrlInput = createStyledTextField("", 35);
    proxyUrlInput.putClientProperty("JTextField.placeholderText", "https://your-host.example/proxies.txt");
    proxyUrlInput.setToolTipText("HTTPS endpoint you control, with one host:port proxy per line");
    gbc.gridx = 1;
    gbc.gridy = 1;
    gbc.weightx = 1;
    panel.add(proxyUrlInput, gbc);

    JButton loadProxyUrlButton = createStyledButton("Load URL", BUTTON_COLOR, false);
    gbc.gridx = 2;
    gbc.weightx = 0;
    panel.add(loadProxyUrlButton, gbc);
    loadProxyUrlButton.addActionListener(new LoadProxiesUrlListener(
        botManager, frame, proxyUrlInput, loadProxyUrlButton, startButton));

    addSectionLabel(panel, "ASSIGNMENT", gbc, 0, 2, 3);
    JLabel explanation = createStyledLabel(
        "Each proxy is used by a group of consecutive bots. The next group moves to the next proxy.");
    explanation.setForeground(TEXT_PRIMARY);
    gbc.gridx = 0;
    gbc.gridy = 3;
    gbc.gridwidth = 3;
    gbc.weightx = 1;
    gbc.insets = new Insets(4, 8, 12, 8);
    panel.add(explanation, gbc);
    gbc.gridwidth = 1;

    addFieldLabel(panel, "Bots per proxy", gbc, 0, 4);
    JSpinner assignmentSpinner = createStyledSpinner(botsPerProxy, 1, 1000, 1);
    assignmentSpinner.addChangeListener(event -> botsPerProxy = (Integer) assignmentSpinner.getValue());
    assignmentSpinner.setToolTipText("Number of consecutive bots assigned to each proxy");
    addComponent(panel, assignmentSpinner, gbc, 1, 4, 0.35);

    addFieldLabel(panel, "Shuffle proxies", gbc, 0, 5);
    shuffleProxiesCheck = createStyledCheckBox();
    shuffleProxiesCheck.setToolTipText("Randomize proxy assignment order");
    addComponent(panel, shuffleProxiesCheck, gbc, 1, 5, 0.35);

    addFieldLabel(panel, "Interval per proxy (seconds)", gbc, 0, 6);
    proxyConnectIntervalSpinner = createStyledSpinner(3, 1, 3600, 1);
    proxyConnectIntervalSpinner.setToolTipText(
        "Wait this many seconds between consecutive bots assigned to the same proxy");
    addComponent(panel, proxyConnectIntervalSpinner, gbc, 1, 6, 0.35);

    JLabel sourceHint = createStyledLabel("Load a proxy file with the button below the window, or fetch a list from your URL.");
    gbc.gridx = 0;
    gbc.gridy = 7;
    gbc.gridwidth = 3;
    gbc.insets = new Insets(18, 8, 8, 8);
    panel.add(sourceHint, gbc);
    return panel;
  }

  private JPanel createChatSettingsPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(PANEL_BACKGROUND);
    panel.setBorder(new EmptyBorder(18, 20, 20, 20));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 8, 8, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;

    addSectionLabel(panel, "CHAT MESSAGES", gbc, 0, 0, 2);
    addFieldLabel(panel, "Messages (one per line)", gbc, 0, 1);
    spamMessagesArea = createStyledTextArea();
    JScrollPane messagesScrollPane = new JScrollPane(spamMessagesArea);
    messagesScrollPane.setPreferredSize(new Dimension(600, 180));
    messagesScrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
    gbc.gridx = 1;
    gbc.gridy = 1;
    gbc.weightx = 1;
    gbc.weighty = 1;
    gbc.fill = GridBagConstraints.BOTH;
    panel.add(messagesScrollPane, gbc);
    gbc.gridwidth = 1;
    gbc.weighty = 0;
    gbc.fill = GridBagConstraints.HORIZONTAL;

    addFieldLabel(panel, "Message interval (seconds)", gbc, 0, 2);
    messageIntervalSpinner = createStyledSpinner(5, 1, 3600, 1);
    addComponent(panel, messageIntervalSpinner, gbc, 1, 2, 0.35);

    addFieldLabel(panel, "Random message suffix", gbc, 0, 3);
    randomSuffixCheck = createStyledCheckBox();
    randomSuffixCheck.setSelected(true);
    randomSuffixCheck.setToolTipText("Append a unique random five-character suffix to each configured message");
    addComponent(panel, randomSuffixCheck, gbc, 1, 3, 0.35);

    addFieldLabel(panel, "Wait before first message", gbc, 0, 4);
    firstMessageCooldownCheck = createStyledCheckBox();
    firstMessageCooldownCheck.setSelected(true);
    firstMessageCooldownCheck.setToolTipText(
        "Wait one full message interval after joining before sending the first message");
    addComponent(panel, firstMessageCooldownCheck, gbc, 1, 4, 0.35);

    JButton applyMessagesButton = createStyledButton("Apply to running bots", START_COLOR, true);
    applyMessagesButton.setToolTipText("Replace the automatic messages and commands for this run");
    applyMessagesButton.addActionListener(event -> {
      int updatedBots = botManager.updateChatMessages(spamMessagesArea.getText());
      if (updatedBots == 0) {
        JOptionPane.showMessageDialog(frame,
            "No bots are running. These messages will be used the next time you start.",
            "Chat messages saved", JOptionPane.INFORMATION_MESSAGE);
      } else {
        JOptionPane.showMessageDialog(frame,
            "Updated automatic messages and commands for " + updatedBots + " bots.",
            "Chat messages updated", JOptionPane.INFORMATION_MESSAGE);
      }
    });
    gbc.gridx = 1;
    gbc.gridy = 5;
    gbc.gridwidth = 1;
    gbc.insets = new Insets(10, 8, 8, 8);
    panel.add(applyMessagesButton, gbc);

    JLabel hint = createStyledLabel(
        "Edit this list during a run and apply it to replace the active bots' messages and commands.");
    gbc.gridx = 0;
    gbc.gridy = 6;
    gbc.gridwidth = 2;
    gbc.weightx = 1;
    gbc.weighty = 0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(12, 8, 8, 8);
    panel.add(hint, gbc);
    return panel;
  }

  private JPanel createActionPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setOpaque(false);
    panel.setBorder(new EmptyBorder(0, 0, 0, 0));

    startButton = createStyledButton("Start test", START_COLOR, true);
    stopButton = createStyledButton("Stop", STOP_COLOR, false);
    stopButton.setEnabled(false);
    JButton loadNamesButton = createStyledButton("Load Names", BUTTON_COLOR, false);
    JButton loadProxiesButton = createStyledButton("Load Proxy File", BUTTON_COLOR, false);

    JPanel buttonGrid = new JPanel(new java.awt.GridLayout(2, 2, 10, 10));
    buttonGrid.setOpaque(false);
    Dimension buttonGridSize = new Dimension(390, 106);
    buttonGrid.setPreferredSize(buttonGridSize);
    buttonGrid.setMinimumSize(buttonGridSize);
    buttonGrid.setMaximumSize(buttonGridSize);
    buttonGrid.add(startButton);
    buttonGrid.add(stopButton);
    buttonGrid.add(loadNamesButton);
    buttonGrid.add(loadProxiesButton);

    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setAcceptAllFileFilterUsed(false);
    FileNameExtensionFilter textFileFilter =
        new FileNameExtensionFilter("Text Files (*.txt)", "txt");
    fileChooser.addChoosableFileFilter(textFileFilter);
    fileChooser.setFileFilter(textFileFilter);

    loadNamesButton.addActionListener(
        new LoadNamesListener(botManager, frame, fileChooser, startButton));

    loadProxiesButton.addActionListener(
        new LoadProxiesListener(botManager, frame, fileChooser, startButton));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 0;
    gbc.weighty = 0;
    gbc.fill = GridBagConstraints.NONE;
    gbc.anchor = GridBagConstraints.CENTER;
    gbc.insets = new Insets(0, 5, 0, 5);
    panel.add(buttonGrid, gbc);

    startButton.addActionListener(action -> {
      if (hostInput == null || portInput == null) {
        LambdaAttackPlus.getLogger().warning(
            "UI components not properly initialized");
        return;
      }

      try {
        AuthMode authMode = switch (authModeBox.getSelectedIndex()) {
          case 1 -> AuthMode.UI;
          case 2 -> AuthMode.CHAT_NO_PREMIUM;
          default -> AuthMode.CHAT;
        };
        String selectedVersion = (String) versionBox.getSelectedItem();
        if (autoRegisterCheck.isSelected() && authMode == AuthMode.UI
            && ("1.21.4".equals(selectedVersion) || "1.21.5".equals(selectedVersion))) {
          JOptionPane.showMessageDialog(frame,
              "UI authentication is not supported for Minecraft " + selectedVersion
                  + ". Choose Chat commands or a version from 1.21.6 onward.",
              "Authentication method unavailable", JOptionPane.WARNING_MESSAGE);
          return;
        }
        Options options = new Options(
            hostInput.getText(),
            Integer.parseInt(portInput.getText()),
            (int) amountSpinner.getValue(),
            (int) delaySpinner.getValue(),
            nameFormatField.getText(),
            GameVersion.findByName((String) versionBox.getSelectedItem()),
            autoRegisterCheck.isSelected(),
            spamMessagesArea.getText(),
            (int) messageIntervalSpinner.getValue(),
            randomSuffixCheck.isSelected(),
            shuffleAccountsCheck.isSelected(),
            shuffleProxiesCheck.isSelected(),
            firstMessageCooldownCheck.isSelected(),
            botsPerProxy,
            authMode,
            (int) proxyConnectIntervalSpinner.getValue());

        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        botManager.getThreadPool().submit(() -> {
          try {
            botManager.start(options);
          } catch (Exception ex) {
            LambdaAttackPlus.getLogger().log(Level.WARNING, ex.getMessage(), ex);
          } finally {
            javax.swing.SwingUtilities.invokeLater(() -> {
              startButton.setEnabled(!botManager.isRunning());
              stopButton.setEnabled(botManager.isRunning());
            });
          }
        });
      } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid settings",
            JOptionPane.WARNING_MESSAGE);
      }
    });

    stopButton.addActionListener(action -> {
      // Signal cancellation on the EDT so creation stops immediately, even if
      // the shared worker pool is busy creating bots or handling chat actions.
      botManager.requestStop();
      stopButton.setEnabled(false);
      Thread stopWorker = new Thread(() -> {
        try {
          botManager.stop();
        } finally {
          javax.swing.SwingUtilities.invokeLater(() -> {
            startButton.setEnabled(!botManager.isRunning());
            stopButton.setEnabled(botManager.isRunning());
          });
        }
      }, "bot-stop-worker");
      stopWorker.setDaemon(true);
      stopWorker.start();
    });

    return panel;
  }

  private JPanel createConsolePanel() {
    JPanel consolePanel = new JPanel(new BorderLayout(0, 12));
    consolePanel.setOpaque(false);

    consolePanel.setBorder(new EmptyBorder(12, 8, 4, 8));
    consolePanel.add(createLogPanel(), BorderLayout.CENTER);
    consolePanel.add(createSayPanel(), BorderLayout.SOUTH);

    return consolePanel;
  }

  private JPanel createSayPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 0));
    panel.setOpaque(false);

    JLabel label = createStyledLabel("Chat command");
    sayInput = createStyledTextField("", 35);
    sayInput.putClientProperty("JTextField.placeholderText", "say <message>");
    sayInput.setToolTipText("Enter say <message>; text goes to chat, while a message starting with / is sent as a command");
    sayButton = createStyledButton("Say", START_COLOR, true);
    Dimension buttonSize = new Dimension(100, 42);
    sayButton.setMinimumSize(buttonSize);
    sayButton.setPreferredSize(buttonSize);
    sayButton.setMaximumSize(buttonSize);

    panel.add(label, BorderLayout.WEST);
    panel.add(sayInput, BorderLayout.CENTER);
    panel.add(sayButton, BorderLayout.EAST);
    sayButton.addActionListener(event -> sendSayCommand());
    sayInput.addActionListener(event -> sendSayCommand());
    return panel;
  }

  private void sendSayCommand() {
    String command = sayInput.getText().strip();
    int separator = 0;
    while (separator < command.length() && !Character.isWhitespace(command.charAt(separator))) {
      separator++;
    }
    if (separator == command.length()
        || !command.substring(0, separator).equalsIgnoreCase("say")) {
      JOptionPane.showMessageDialog(frame, "Use this format: say <message>",
          "Invalid command", JOptionPane.WARNING_MESSAGE);
      return;
    }

    String message = command.substring(separator).strip();
    if (message.isEmpty()) {
      JOptionPane.showMessageDialog(frame, "Enter a message after say.",
          "Empty message", JOptionPane.WARNING_MESSAGE);
      return;
    }

    sayButton.setEnabled(false);
    botManager.getThreadPool().submit(() -> {
      try {
        int sentCount = botManager.sendSayToConnectedBots(message);
        javax.swing.SwingUtilities.invokeLater(() -> {
          if (sentCount > 0) {
            sayInput.setText("");
          }
          sayButton.setEnabled(true);
          if (sentCount == 0) {
            JOptionPane.showMessageDialog(frame, "No connected bots are available to send the message.",
                "No connected bots", JOptionPane.INFORMATION_MESSAGE);
          }
        });
      } catch (RuntimeException ex) {
        LambdaAttackPlus.getLogger().log(Level.WARNING, "Could not send say message", ex);
        javax.swing.SwingUtilities.invokeLater(() -> {
          sayButton.setEnabled(true);
          JOptionPane.showMessageDialog(frame, ex.getMessage(), "Send error",
              JOptionPane.WARNING_MESSAGE);
        });
      }
    });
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
    logArea.setToolTipText("Repeated identical chat messages received within 10 seconds are shown once");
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

  private JTextArea createStyledTextArea() {
    JTextArea textArea = new JTextArea(3, 30);
    textArea.setLineWrap(true);
    textArea.setWrapStyleWord(true);
    textArea.setBackground(FIELD_BACKGROUND);
    textArea.setForeground(TEXT_PRIMARY);
    textArea.setCaretColor(TEXT_PRIMARY);
    textArea.setFont(UI_FONT);
    textArea.setBorder(new EmptyBorder(7, 10, 7, 10));
    textArea.setToolTipText(
        "One message per line; each bot waits the configured interval after joining before its first message");
    return textArea;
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

  private static int compareVersions(String left, String right) {
    String[] leftParts = left.split("\\.");
    String[] rightParts = right.split("\\.");
    int partCount = Math.max(leftParts.length, rightParts.length);
    for (int index = 0; index < partCount; index++) {
      int leftPart = index < leftParts.length ? Integer.parseInt(leftParts[index]) : 0;
      int rightPart = index < rightParts.length ? Integer.parseInt(rightParts[index]) : 0;
      int comparison = Integer.compare(leftPart, rightPart);
      if (comparison != 0) {
        return comparison;
      }
    }
    return 0;
  }

  private JButton createStyledButton(
      String text,
      Color baseColor,
      boolean primary) {

    JButton button = new JButton(text);
    Dimension buttonSize = new Dimension(170, 48);
    button.setMinimumSize(buttonSize);
    button.setPreferredSize(new Dimension(190, 48));
    button.setMaximumSize(new Dimension(190, 48));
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

}
