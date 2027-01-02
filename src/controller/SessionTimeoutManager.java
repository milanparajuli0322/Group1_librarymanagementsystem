package controller;

import dao.ActivityLogDAO;
import dao.ApplicationSettingsDAO;
import model.UserSession;
import view.LoginFrame;
import view.MainWindow;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class SessionTimeoutManager
{
    private final MainWindow mainWindow;
    private final Timer idleTimer;
    private final Timer warningTimer;
    private final AWTEventListener activityListener;

    private JDialog warningDialog;
    private WindowAdapter windowLifecycleListener;
    private boolean active;
    private int timeoutMinutes;

    public SessionTimeoutManager(MainWindow mainWindow)
    {
        this.mainWindow = mainWindow;

        try
        {
            timeoutMinutes = new ApplicationSettingsDAO()
                    .getSessionTimeoutMinutes();

            if (timeoutMinutes < 2 || timeoutMinutes > 1440)
            {
                timeoutMinutes = 5;
            }
        }
        catch (RuntimeException e)
        {
            timeoutMinutes = 5;
        }

        idleTimer = new Timer(
                timeoutMinutes * 60 * 1000,
                e -> expireSession()
        );

        idleTimer.setRepeats(false);

        warningTimer = new Timer(
                (timeoutMinutes - 1) * 60 * 1000,
                e -> showWarning()
        );

        warningTimer.setRepeats(false);

        activityListener = event ->
        {
            if (!active || !(event.getSource() instanceof Component))
            {
                return;
            }

            Component component = (Component) event.getSource();

            if (belongsToApplication(component)
                    && !belongsToWarningDialog(component))
            {
                resetTimers();
            }
        };
    }

    public void start()
    {
        if (active || windowLifecycleListener != null)
        {
            return;
        }

        windowLifecycleListener = new WindowAdapter()
        {
            @Override
            public void windowOpened(WindowEvent e)
            {
                activate();
            }

            @Override
            public void windowClosed(WindowEvent e)
            {
                stop();
            }
        };

        mainWindow.addWindowListener(windowLifecycleListener);

        if (mainWindow.isShowing())
        {
            activate();
        }
    }

    public void updateTimeoutMinutes(int minutes)
    {
        if (minutes < 2 || minutes > 1440)
        {
            throw new IllegalArgumentException(
                    "Session timeout must be between 2 and 1440 minutes."
            );
        }

        timeoutMinutes = minutes;

        idleTimer.setInitialDelay(timeoutMinutes * 60 * 1000);
        idleTimer.setDelay(timeoutMinutes * 60 * 1000);

        warningTimer.setInitialDelay(
                (timeoutMinutes - 1) * 60 * 1000
        );

        warningTimer.setDelay(
                (timeoutMinutes - 1) * 60 * 1000
        );

        if (active)
        {
            resetTimers();
        }
    }

    private void activate()
    {
        if (active)
        {
            return;
        }

        active = true;

        Toolkit.getDefaultToolkit().addAWTEventListener(
                activityListener,
                AWTEvent.MOUSE_EVENT_MASK
                | AWTEvent.MOUSE_MOTION_EVENT_MASK
                | AWTEvent.MOUSE_WHEEL_EVENT_MASK
                | AWTEvent.KEY_EVENT_MASK
        );

        resetTimers();
    }

    public void stop()
    {
        active = false;

        idleTimer.stop();
        warningTimer.stop();

        Toolkit.getDefaultToolkit().removeAWTEventListener(
                activityListener
        );

        closeWarningDialog();

        if (windowLifecycleListener != null)
        {
            mainWindow.removeWindowListener(windowLifecycleListener);
            windowLifecycleListener = null;
        }
    }

    private void resetTimers()
    {
        if (!active)
        {
            return;
        }

        closeWarningDialog();

        idleTimer.restart();
        warningTimer.restart();
    }

    private void showWarning()
    {
        if (!active || warningDialog != null)
        {
            return;
        }

        SoundManager.playReminder();

        JOptionPane optionPane = new JOptionPane(
                "Your session will expire in 1 minute due to inactivity.\n"
                + "Move your mouse or press a key to continue.",
                JOptionPane.WARNING_MESSAGE,
                JOptionPane.DEFAULT_OPTION
        );

        JDialog dialog = optionPane.createDialog(
                mainWindow,
                "Session Expiring"
        );

        warningDialog = dialog;

        dialog.setModal(false);
        dialog.setAlwaysOnTop(true);

        dialog.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosed(WindowEvent e)
            {
                if (warningDialog == dialog)
                {
                    warningDialog = null;
                }
            }
        });

        dialog.setVisible(true);
    }

    private void closeWarningDialog()
    {
        if (warningDialog != null)
        {
            JDialog dialog = warningDialog;
            warningDialog = null;
            dialog.dispose();
        }
    }

    private boolean belongsToApplication(Component component)
    {
        Window window = SwingUtilities.getWindowAncestor(component);

        while (window != null)
        {
            if (window == mainWindow)
            {
                return true;
            }

            window = window.getOwner();
        }

        return false;
    }

    private boolean belongsToWarningDialog(Component component)
    {
        Window window = SwingUtilities.getWindowAncestor(component);

        return warningDialog != null
                && (window == warningDialog
                || warningDialog.isAncestorOf(component));
    }

    private void expireSession()
    {
        if (!active)
        {
            return;
        }

        SoundManager.playWarning();

        stop();

        String username = UserSession.isLoggedIn()
                ? UserSession.getCurrentUser().getUsername()
                : "SYSTEM";

        Integer userId = UserSession.isLoggedIn()
                ? UserSession.getCurrentUser().getId()
                : null;

        ActivityLogDAO.logActivity(
                userId,
                username,
                "SESSION_TIMEOUT",
                "Session expired due to inactivity"
        );

        UserSession.logout();

        mainWindow.dispose();

        LoginFrame loginFrame = new LoginFrame();

        new LoginController(loginFrame);

        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }
}
