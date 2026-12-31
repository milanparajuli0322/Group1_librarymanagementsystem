package controller;

import dao.ActivityLogDAO;
import dao.UserDAO;
import model.User;
import model.UserSession;
import view.MainWindow;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;

public class ChangePasswordController
{
    private final MainWindow parent;
    private final UserController userController;
    private final UserDAO userDAO;
    private final OtpService otpService;

    public ChangePasswordController(MainWindow parent)
    {
        this.parent = parent;
        this.userController = new UserController();
        this.userDAO = new UserDAO();
        this.otpService = new OtpService();
    }

    public void startChangePassword()
    {
        if (!userController.isLoggedIn())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    parent,
                    "You must be logged in to change your password.",
                    "Change Password",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        User currentUser = UserSession.getCurrentUser();

        if (currentUser == null || currentUser.getEmail() == null
                || currentUser.getEmail().trim().isEmpty())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    parent,
                    "Your account does not have a registered email address.",
                    "Change Password",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String email = currentUser.getEmail().trim();

        User verifiedUser = userDAO.findActiveUserByEmail(email);

        if (verifiedUser == null)
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    parent,
                    "No active account was found with your registered email.",
                    "Account Not Found",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        SoundManager.playClick();

        int confirm = JOptionPane.showConfirmDialog(
                parent,
                "Account verified.\n\nSend verification code to:\n" + email
                        + "\n\nDo you want to continue?",
                "Verify Email",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION)
        {
            return;
        }

        String error = otpService.sendOtp(email);

        if (error != null)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    parent,
                    "Unable to send verification email.\n" + error,
                    "Email Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        SoundManager.playSuccess();

        ActivityLogDAO.logActivity(
                currentUser.getId(),
                currentUser.getUsername(),
                "CHANGE_PASSWORD_OTP_SENT",
                "Verification code sent to " + email
        );

        JOptionPane.showMessageDialog(
                parent,
                "A verification code has been sent to:\n" + email,
                "Code Sent",
                JOptionPane.INFORMATION_MESSAGE
        );

        JTextField otpField = new JTextField();

        JPanel otpPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        otpPanel.add(new JLabel("Enter the verification code:"));
        otpPanel.add(otpField);

        SoundManager.playClick();

        int otpResult = JOptionPane.showConfirmDialog(
                parent,
                otpPanel,
                "Verify Email",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (otpResult != JOptionPane.OK_OPTION)
        {
            return;
        }

        String verifyError = otpService.verify(otpField.getText());

        if (verifyError != null)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    parent,
                    verifyError,
                    "Verification Failed",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        SoundManager.playSuccess();

        ActivityLogDAO.logActivity(
                currentUser.getId(),
                currentUser.getUsername(),
                "CHANGE_PASSWORD_VERIFIED",
                "Email verification succeeded for password change"
        );

        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        JPanel passwordPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        passwordPanel.add(new JLabel("New Password:"));
        passwordPanel.add(newPasswordField);
        passwordPanel.add(new JLabel("Confirm New Password:"));
        passwordPanel.add(confirmPasswordField);

        SoundManager.playClick();

        int passwordResult = JOptionPane.showConfirmDialog(
                parent,
                passwordPanel,
                "Set New Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (passwordResult != JOptionPane.OK_OPTION)
        {
            return;
        }

        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (!userController.isValidPassword(newPassword))
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    parent,
                    "Password must be at least 8 characters and contain uppercase, lowercase, and a number.",
                    "Invalid Password",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!newPassword.equals(confirmPassword))
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    parent,
                    "New password and confirmation do not match.",
                    "Password Mismatch",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (userDAO.changeOwnPasswordAfterVerification(
                currentUser.getId(), newPassword))
        {
            SoundManager.playSuccess();

            ActivityLogDAO.logActivity(
                    currentUser.getId(),
                    currentUser.getUsername(),
                    "PASSWORD_CHANGED",
                    "Password changed via email verification"
            );

            JOptionPane.showMessageDialog(
                    parent,
                    "Your password has been changed successfully.",
                    "Password Changed",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        else
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    parent,
                    "Password change failed. Please try again.",
                    "Change Password Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
