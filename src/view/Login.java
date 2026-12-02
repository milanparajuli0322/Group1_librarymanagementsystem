package view;

public class Login extends javax.swing.JFrame 
{
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Login.class.getName());
    
    public Login() 
    {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        librabiglogo = new javax.swing.JLabel();
        logiintocontinuelabel = new javax.swing.JLabel();
        loginboxpanel = new javax.swing.JPanel();
        usernamelabel = new javax.swing.JLabel();
        passwordlabel = new javax.swing.JLabel();
        usernamefieldbox = new javax.swing.JTextField();
        passwordfieldbox = new javax.swing.JPasswordField();
        loginbutton = new javax.swing.JButton();
        forgotpasswordbutton = new javax.swing.JButton();
        clearbutton = new javax.swing.JButton();
        wallpaperpanel = new view.BackgroundPanel("/images/wallpaper.png");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1000, 850));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        librabiglogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Logo.png"))); // NOI18N
        getContentPane().add(librabiglogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 140, 590, 210));

        logiintocontinuelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        logiintocontinuelabel.setText("Log in to continue");
        getContentPane().add(logiintocontinuelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 340, 150, 50));

        loginboxpanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        loginboxpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        usernamelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        usernamelabel.setText("Username or Email :");
        loginboxpanel.add(usernamelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 210, 30));

        passwordlabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        passwordlabel.setText("Password :");
        loginboxpanel.add(passwordlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 100, 30));
        loginboxpanel.add(usernamefieldbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 40, 260, 30));
        loginboxpanel.add(passwordfieldbox, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 80, 260, 30));

        loginbutton.setText("Login");
        loginboxpanel.add(loginbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 170, 210, 30));

        forgotpasswordbutton.setText("Forgot Password?");
        loginboxpanel.add(forgotpasswordbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 130, 210, 30));

        clearbutton.setText("Clear");
        loginboxpanel.add(clearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 130, 210, 30));

        getContentPane().add(loginboxpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 400, 480, 230));

        javax.swing.GroupLayout wallpaperpanelLayout = new javax.swing.GroupLayout(wallpaperpanel);
        wallpaperpanel.setLayout(wallpaperpanelLayout);
        wallpaperpanelLayout.setHorizontalGroup(
            wallpaperpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1000, Short.MAX_VALUE)
        );
        wallpaperpanelLayout.setVerticalGroup(
            wallpaperpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 830, Short.MAX_VALUE)
        );

        getContentPane().add(wallpaperpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1000, 830));

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
