package view;

import controller.LoginController;
import database.DatabaseInitializer;
import model.User;

public class Login extends javax.swing.JFrame 
{
    private final LoginController loginController;
    
    public Login()
    {
        DatabaseInitializer.initialize();

        initComponents();

        loginController = new LoginController();
<<<<<<< HEAD
        
=======

        loginbutton.addActionListener(this::loginbuttonActionPerformed);

>>>>>>> deaa8d4 (feat : implement login and logout functionality)
        clearbutton.addActionListener(e ->
        {
            usernamefieldbox.setText("");
            passwordfieldbox.setText("");
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        wallpaperpanel = new view.BackgroundPanel("/images/wallpaper.png");
        librabiglogo = new javax.swing.JLabel();
        logiintocontinuelabel = new javax.swing.JLabel();
        loginboxpanel = new view.RoundedPanel();
        usernamelabel = new javax.swing.JLabel();
        passwordlabel = new javax.swing.JLabel();
        usernamefieldbox = new javax.swing.JTextField();
        passwordfieldbox = new javax.swing.JPasswordField();
        loginbutton = new javax.swing.JButton();
        forgotpasswordbutton = new javax.swing.JButton();
        clearbutton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        wallpaperpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        librabiglogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Logo.png"))); // NOI18N
        wallpaperpanel.add(librabiglogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 140, 590, 210));

        logiintocontinuelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        logiintocontinuelabel.setForeground(new java.awt.Color(3, 0, 0));
        logiintocontinuelabel.setText("Log in to continue");
        wallpaperpanel.add(logiintocontinuelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 340, 150, 50));

        loginboxpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        usernamelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        usernamelabel.setForeground(new java.awt.Color(21, 0, 0));
        usernamelabel.setText("Username or Email :");
        loginboxpanel.add(usernamelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 210, 30));

        passwordlabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        passwordlabel.setForeground(new java.awt.Color(30, 0, 0));
        passwordlabel.setText("Password :");
        loginboxpanel.add(passwordlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 100, 30));

        usernamefieldbox.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        usernamefieldbox.addActionListener(this::usernamefieldboxActionPerformed);
        loginboxpanel.add(usernamefieldbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 40, 260, 30));

        passwordfieldbox.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        passwordfieldbox.addActionListener(this::passwordfieldboxActionPerformed);
        loginboxpanel.add(passwordfieldbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 80, 260, 30));

        loginbutton.setBackground(new java.awt.Color(30, 41, 59));
        loginbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        loginbutton.setForeground(new java.awt.Color(255, 255, 255));
        loginbutton.setText("Login");
        loginbutton.setFocusPainted(false);
        loginbutton.addActionListener(this::loginbuttonActionPerformed);
        loginboxpanel.add(loginbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 170, 210, 30));

        forgotpasswordbutton.setBackground(new java.awt.Color(71, 85, 105));
        forgotpasswordbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        forgotpasswordbutton.setForeground(new java.awt.Color(255, 255, 255));
        forgotpasswordbutton.setText("Forgot Password?");
        forgotpasswordbutton.setFocusPainted(false);
        loginboxpanel.add(forgotpasswordbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 130, 210, 30));

        clearbutton.setBackground(new java.awt.Color(71, 85, 105));
        clearbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        clearbutton.setForeground(new java.awt.Color(255, 255, 255));
        clearbutton.setText("Clear");
        clearbutton.setFocusPainted(false);
        loginboxpanel.add(clearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 130, 210, 30));

        wallpaperpanel.add(loginboxpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 400, 480, 230));

        getContentPane().add(wallpaperpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1100, 830));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void loginbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_loginbuttonActionPerformed
        String username = usernamefieldbox.getText().trim();
        String password = String.valueOf(passwordfieldbox.getPassword());

<<<<<<< HEAD
        boolean success = loginController.login(username, password);
        if(success)
        {
            MainWindow mainWindow = new MainWindow();
            mainWindow.setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_loginbuttonActionPerformed

=======
        if (username.isEmpty() && password.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Username/email and password are required.",
                    "Login Validation",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            usernamefieldbox.requestFocus();
            return;
        }

        if (username.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Please enter your username or email.",
                    "Login Validation",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            usernamefieldbox.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Please enter your password.",
                    "Login Validation",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            passwordfieldbox.requestFocus();
            return;
        }

        User user = loginController.login(username, password);

       if (user != null) {
            MainWindow mainWindow = new MainWindow();
            mainWindow.setLocationRelativeTo(null);
            mainWindow.setVisible(true);
            this.dispose();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Invalid username/email or password. Please try again.",
                    "Login Failed",
                    javax.swing.JOptionPane.ERROR_MESSAGE);

            usernamefieldbox.setText("");
            passwordfieldbox.setText("");
            usernamefieldbox.requestFocus();
        }
    }//GEN-LAST:event_loginbuttonActionPerformed

    private void usernamefieldboxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_usernamefieldboxActionPerformed
        loginbutton.doClick();
    }//GEN-LAST:event_usernamefieldboxActionPerformed

    private void passwordfieldboxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passwordfieldboxActionPerformed
        loginbutton.doClick();
    }//GEN-LAST:event_passwordfieldboxActionPerformed

>>>>>>> deaa8d4 (feat : implement login and logout functionality)
    public static void main(String args[]) 
    {
        java.awt.EventQueue.invokeLater(() -> new Login().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton clearbutton;
    private javax.swing.JButton forgotpasswordbutton;
    private javax.swing.JLabel librabiglogo;
    private javax.swing.JLabel logiintocontinuelabel;
    private javax.swing.JPanel loginboxpanel;
    private javax.swing.JButton loginbutton;
    private javax.swing.JPasswordField passwordfieldbox;
    private javax.swing.JLabel passwordlabel;
    private javax.swing.JTextField usernamefieldbox;
    private javax.swing.JLabel usernamelabel;
    private javax.swing.JPanel wallpaperpanel;
    // End of variables declaration//GEN-END:variables
}
