package controller;

import dao.ApplicationSettingsDAO;
import model.UserSession;
import view.SettingsPanel;
import javax.swing.JOptionPane;

public class SettingsController
{
    private final SettingsPanel view;
    private final ApplicationSettingsDAO settingsDAO;

    public SettingsController(SettingsPanel view)
    {
        this.view = view;
        settingsDAO = new ApplicationSettingsDAO();

        if (!UserSession.isAdmin())
        {
            return;
        }

        loadSettings();

        view.addSaveListener(e -> saveSettings());
    }

    private void loadSettings()
    {
        try
        {
            int timeoutMinutes = settingsDAO.getSessionTimeoutMinutes();
            view.setTimeoutMinutes(timeoutMinutes);
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to load application settings: " + e.getMessage(),
                    "Settings Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void saveSettings()
    {
        if (!UserSession.isAdmin())
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Only administrators can modify application settings.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try
        {
            int timeoutMinutes = view.getTimeoutMinutes();

            settingsDAO.updateSessionTimeoutMinutes(timeoutMinutes);

            JOptionPane.showMessageDialog(
                    view,
                    "Session timeout updated successfully.",
                    "Settings Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to save application settings: " + e.getMessage(),
                    "Settings Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
