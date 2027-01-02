package controller;

import dao.ActivityLogDAO;
import dao.UserDAO;
import model.User;
import view.LoginFrame;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.GridLayout;

public class ForgotPasswordController
{
    private final LoginFrame view;
    private final UserDAO userDAO;
    private final UserController userController;
    private final OtpService otpService;

    public ForgotPasswordController(LoginFrame view)
    {
        this.view = view;
        this.userDAO = new UserDAO();
        this.userController = new UserController();
        this.otpService = new OtpService();
    }

    public void startForgotPassword()
    {
        JTextField emailField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Enter your registered email:"));
        panel.add(emailField);

        SoundManager.playClick();

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Forgot Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String email = emailField.getText().trim();

        if (email.isEmpty())
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please enter your email.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!userController.isValidEmail(email))
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        User targetUser = userDAO.findActiveUserByEmail(email);

        if (targetUser == null)
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "No active account was found with that email.",
                    "Account Not Found",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        SoundManager.playClick();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Account verified.\n\nSend verification code to:\n" + email + " ?",
                "Send Verification Code",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION)
        {
            return;
        }

        sendOtpThenContinue(email, targetUser);
    }

    private void sendOtpThenContinue(String email, User targetUser)
    {
        JOptionPane sendingPane = new JOptionPane(
                "Sending verification code...",
                JOptionPane.INFORMATION_MESSAGE,
                JOptionPane.DEFAULT_OPTION,
                null,
                new Object[]{},
                null
        );

        JDialog sendingDialog = sendingPane.createDialog(view, "Sending");
        sendingDialog.setModal(false);
        sendingDialog.setLocationRelativeTo(view);
        sendingDialog.setVisible(true);

        new SwingWorker<String, Void>()
        {
            @Override
            protected String doInBackground()
            {
                return otpService.sendOtp(email);
            }

            @Override
            protected void done()
            {
                sendingDialog.dispose();

                String error;
                try
                {
                    error = get();
                }
                catch (Exception ex)
                {
                    error = "send-failed";
                }

                if (error != null)
                {
                    SoundManager.playError();

                    JOptionPane.showMessageDialog(
                            view,
                            "Could not send the verification email. "
                                    + "Check your internet connection and try again.",
                            "Email Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                SoundManager.playSuccess();

                ActivityLogDAO.logActivity(
                        targetUser.getId(),
                        targetUser.getUsername(),
                        "PASSWORD_RESET_OTP_SENT",
                        "Verification code sent to " + email
                );

                JOptionPane.showMessageDialog(
                        view,
                        "A verification code has been sent to:\n" + email,
                        "Code Sent",
                        JOptionPane.INFORMATION_MESSAGE
                );

                askForOtpAndResetPassword(targetUser);
            }
        }.execute();
    }

    private void askForOtpAndResetPassword(User targetUser)
    {
        JTextField otpField = new JTextField();

        JPanel otpPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        otpPanel.add(new JLabel("Enter the verification code:"));
        otpPanel.add(otpField);

        SoundManager.playClick();

        int otpResult = JOptionPane.showConfirmDialog(
                view,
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
                    view,
                    verifyError,
                    "Verification Failed",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        SoundManager.playSuccess();

        ActivityLogDAO.logActivity(
                targetUser.getId(),
                targetUser.getUsername(),
                "PASSWORD_RESET_VERIFIED",
                "Email verification succeeded for password reset"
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
                view,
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
                    view,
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
                    view,
                    "New password and confirmation do not match.",
                    "Password Mismatch",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (userDAO.changeOwnPasswordAfterVerification(targetUser.getId(), newPassword))
        {
            SoundManager.playSuccess();

            ActivityLogDAO.logActivity(
                    targetUser.getId(),
                    targetUser.getUsername(),
                    "PASSWORD_RESET_COMPLETED",
                    "Password reset successfully via email verification"
            );

            JOptionPane.showMessageDialog(
                    view,
                    "Your password has been reset successfully.\nYou can now log in with your new password.",
                    "Password Reset Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        else
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Password reset failed. Please try again.",
                    "Reset Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
