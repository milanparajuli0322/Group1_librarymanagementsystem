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

        view.addSaveListener(e -> saveSettings());

        if (UserSession.isAdmin())
        {
            loadSettings();
        }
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
            showAdminAccessRequired();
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

    private void showAdminAccessRequired()
    {
        JOptionPane.showMessageDialog(
                view,
                "Access denied. Administrator access required.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
