package zeliusdev.lambdaAttackPlus.gui;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

public final class ProxyAssignmentDialog {

  private ProxyAssignmentDialog() {
  }

  public static Integer showDialog(Frame owner, int currentBotsPerProxy) {
    JDialog dialog = new JDialog(owner, "Proxy assignment", Dialog.ModalityType.APPLICATION_MODAL);
    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    JPanel content = new JPanel(new BorderLayout(12, 12));
    content.setBorder(new EmptyBorder(16, 16, 16, 16));
    content.add(new JLabel("Consecutive bots assigned to each proxy:"), BorderLayout.NORTH);

    JPanel assignmentPanel = new JPanel(new BorderLayout(8, 8));
    JSpinner botsPerProxySpinner = new JSpinner(new SpinnerNumberModel(currentBotsPerProxy, 1, 1000, 1));
    assignmentPanel.add(botsPerProxySpinner, BorderLayout.NORTH);
    assignmentPanel.add(new JLabel("After this group, assignment rotates to the next proxy."), BorderLayout.SOUTH);
    content.add(assignmentPanel, BorderLayout.CENTER);

    Integer[] selectedValue = new Integer[1];
    JButton cancelButton = new JButton("Cancel");
    cancelButton.addActionListener(event -> dialog.dispose());
    JButton saveButton = new JButton("Save");
    saveButton.addActionListener(event -> {
      selectedValue[0] = (Integer) botsPerProxySpinner.getValue();
      dialog.dispose();
    });

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttons.add(cancelButton);
    buttons.add(saveButton);
    content.add(buttons, BorderLayout.PAGE_END);

    dialog.setContentPane(content);
    dialog.getRootPane().setDefaultButton(saveButton);
    dialog.pack();
    dialog.setLocationRelativeTo(owner);
    dialog.setVisible(true);
    return selectedValue[0];
  }
}
