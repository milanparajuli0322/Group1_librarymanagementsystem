package view;

import java.awt.event.ActionListener;
import java.awt.event.MouseListener;

public class LoginFrame extends javax.swing.JFrame
{
    public LoginFrame()
    {
        initComponents();
        setSize(1016, 700);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    public String getUsername()
    {
        return usernamefieldbox.getText().trim();
    }

    public String getPassword()
    {
        return new String(passwordfieldbox.getPassword());
    }

    public void clearFields()
    {
        usernamefieldbox.setText("");
        passwordfieldbox.setText("");
    }

    public void focusUsername()
    {
        usernamefieldbox.requestFocus();
    }

    public void addLoginListener(ActionListener listener)
    {
        loginbutton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener)
    {
        clearbutton.addActionListener(listener);
    }

    public void addUsernameEnterListener(ActionListener listener)
    {
        usernamefieldbox.addActionListener(listener);
    }

    public void addPasswordEnterListener(ActionListener listener)
    {
        passwordfieldbox.addActionListener(listener);
    }

    public void addForgotPasswordListener(ActionListener listener)
    {
        forgotpasswordbutton.addActionListener(listener);
    }

    public void addUsernameClickListener(MouseListener listener)
    {
        usernamefieldbox.addMouseListener(listener);
    }

    public void addPasswordClickListener(MouseListener listener)
    {
        passwordfieldbox.addMouseListener(listener);
    }

    public void focusPassword()
    {
        passwordfieldbox.requestFocusInWindow();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        wallpaperpanel = new view.BackgroundPanel("/images/MainWallpaper.png");
        librabiglogo = new javax.swing.JLabel();
        loginboxpanel = new view.RoundedPanel();
        usernamelabel = new javax.swing.JLabel();
        passwordlabel = new javax.swing.JLabel();
        usernamefieldbox = new javax.swing.JTextField();
        passwordfieldbox = new javax.swing.JPasswordField();
        loginbutton = new javax.swing.JButton();
        forgotpasswordbutton = new javax.swing.JButton();
        clearbutton = new javax.swing.JButton();
        logiintocontinuelabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        wallpaperpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        librabiglogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Logo.png"))); // NOI18N
        wallpaperpanel.add(librabiglogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 100, 580, 180));

        loginboxpanel.setBackground(new java.awt.Color(255, 255, 255));
        loginboxpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        usernamelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        usernamelabel.setForeground(new java.awt.Color(255, 255, 255));
        usernamelabel.setText("Username or Email :");
        loginboxpanel.add(usernamelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 190, 30));

        passwordlabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        passwordlabel.setForeground(new java.awt.Color(255, 255, 255));
        passwordlabel.setText("Password :");
        loginboxpanel.add(passwordlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 100, 30));

        usernamefieldbox.setBackground(new java.awt.Color(71, 85, 105));
        usernamefieldbox.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        usernamefieldbox.setForeground(new java.awt.Color(255, 255, 255));
        usernamefieldbox.setCaretColor(new java.awt.Color(255, 255, 255));
        loginboxpanel.add(usernamefieldbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 40, 260, 30));

        passwordfieldbox.setBackground(new java.awt.Color(71, 85, 105));
        passwordfieldbox.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        passwordfieldbox.setForeground(new java.awt.Color(255, 255, 255));
        passwordfieldbox.setCaretColor(new java.awt.Color(255, 255, 255));
        loginboxpanel.add(passwordfieldbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 80, 260, 30));

        loginbutton.setBackground(new java.awt.Color(30, 41, 59));
        loginbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        loginbutton.setForeground(new java.awt.Color(255, 255, 255));
        loginbutton.setText("Login");
        loginbutton.setFocusPainted(false);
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

        wallpaperpanel.add(loginboxpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 320, 480, 230));

        logiintocontinuelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        logiintocontinuelabel.setForeground(new java.awt.Color(255, 255, 255));
        logiintocontinuelabel.setText("Log in to continue");
        wallpaperpanel.add(logiintocontinuelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 260, 150, 50));

        getContentPane().add(wallpaperpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1070, 860));

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
