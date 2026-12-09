package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class SettingsPanel extends JPanel
{
    private final JSpinner timeoutSpinner;
    private final JButton saveButton;

    public SettingsPanel()
    {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Application Settings");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        JLabel timeoutLabel = new JLabel("Session Timeout (minutes):");
        timeoutLabel.setFont(new Font("Arial", Font.PLAIN, 15));

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(timeoutLabel, gbc);

        timeoutSpinner = new JSpinner(
                new SpinnerNumberModel(5, 2, 1440, 1)
        );

        timeoutSpinner.setPreferredSize(new Dimension(100, 30));

        gbc.gridx = 1;
        gbc.gridy = 1;
        add(timeoutSpinner, gbc);

        JLabel warningLabel = new JLabel(
                "Users will receive a warning 1 minute before automatic logout."
        );
        warningLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        warningLabel.setForeground(Color.GRAY);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        add(warningLabel, gbc);

        saveButton = new JButton("Save Settings");
        saveButton.setFocusPainted(false);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(saveButton, gbc);
    }

    public int getTimeoutMinutes()
    {
        return (Integer) timeoutSpinner.getValue();
    }

    public void setTimeoutMinutes(int minutes)
    {
        timeoutSpinner.setValue(minutes);
    }

    public void addSaveListener(ActionListener listener)
    {
        saveButton.addActionListener(listener);
    }
}
