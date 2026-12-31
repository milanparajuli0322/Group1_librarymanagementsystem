package controller;

import dao.ApplicationSettingsDAO;
import model.UserSession;
import view.SettingsPanel;

import javax.swing.JOptionPane;

public class SettingsController
{
    private final SettingsPanel view;
    private final ApplicationSettingsDAO settingsDAO;
    private final SessionTimeoutManager sessionTimeoutManager;

    public SettingsController(
            SettingsPanel view,
            SessionTimeoutManager sessionTimeoutManager)
    {
        this.view = view;
        this.sessionTimeoutManager = sessionTimeoutManager;
        this.settingsDAO = new ApplicationSettingsDAO();

        view.addSaveListener(e -> persistSettings());
        view.addFineSaveListener(e -> persistFineSettings());

        if (UserSession.isAdmin())
        {
            loadSettings();
        }

        view.addComboBoxSelectionListener(
                e -> SoundManager.playClick());
    }

    private void loadSettings()
    {
        try
        {
            view.setTimeoutMinutes(
                    settingsDAO.getSessionTimeoutMinutes());

            view.setOverdueFine(
                    settingsDAO.getOverdueFinePerDay());

            view.setLostBookFine(
                    settingsDAO.getLostBookFine());

            view.setDamagedBookFine(
                    settingsDAO.getDamagedBookFine());
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to load application settings: " + e.getMessage(),
                    "Settings Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void persistSettings()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminRequired();
            return;
        }

        try
        {
            int timeoutMinutes = view.getTimeoutMinutes();

            settingsDAO.updateSessionTimeoutMinutes(timeoutMinutes);
            sessionTimeoutManager.updateTimeoutMinutes(timeoutMinutes);

            SoundManager.playSuccess();

            JOptionPane.showMessageDialog(
                    view,
                    "Session timeout updated successfully.",
                    "Settings Saved",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to save application settings: " + e.getMessage(),
                    "Settings Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void persistFineSettings()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminRequired();
            return;
        }

        try
        {
            int overdueFine = view.getOverdueFine();
            int lostFine = view.getLostBookFine();
            int damagedFine = view.getDamagedBookFine();

            settingsDAO.updateFineSettings(
                    overdueFine,
                    lostFine,
                    damagedFine);

            SoundManager.playSuccess();

            JOptionPane.showMessageDialog(
                    view,
                    "Fine settings updated successfully.",
                    "Settings Saved",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to save fine settings: " + e.getMessage(),
                    "Settings Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void warnAdminRequired()
    {
        SoundManager.playWarning();

        JOptionPane.showMessageDialog(
                view,
                "Access denied. Administrator access required.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE);
    }
}
