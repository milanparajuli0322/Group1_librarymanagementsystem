package view;
import dao.ActivityLogDAO;
import model.User;

import controller.UserController;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.CardLayout;

public class MainWindow extends javax.swing.JFrame
{
    private User currentUser;
    private final CardLayout cardLayout = new CardLayout();
    private final UserController userController = new UserController();

    private boolean isAccountsOpen = false;

    private javax.swing.JButton changePasswordButton;
    private javax.swing.JButton logoutButton;

    public MainWindow()
    {
        this(null);
    }

    public MainWindow(User user)
    {
        this.currentUser = user;

        initComponents();
        setupPages();
        setupExtraButtons();

        sidebaraccountsbutton8.setVisible(
                model.UserSession.isAdmin()
        );

        setLocationRelativeTo(null);
    }

    private void setupExtraButtons()
    {
        changePasswordButton = new javax.swing.JButton();
        changePasswordButton.setText("Change Password");
        changePasswordButton.setFont(
                new java.awt.Font("Liberation Sans", 0, 16)
        );
        changePasswordButton.setFocusPainted(false);

        changePasswordButton.addActionListener(e ->
                changePasswordButtonActionPerformed(e)
        );

        sidebarpanel.add(
                changePasswordButton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        0, 560, 210, 40
                )
        );

        logoutButton = new javax.swing.JButton();
        logoutButton.setText("Logout");
        logoutButton.setFont(
                new java.awt.Font("Liberation Sans", 0, 16)
        );
        logoutButton.setFocusPainted(false);

        logoutButton.addActionListener(e ->
                logoutButtonActionPerformed(e)
        );

        sidebarpanel.add(
                logoutButton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        0, 600, 210, 40
                )
        );
    }
     
    private void setupPages()
    {
        contentpanel.setLayout(cardLayout);

        contentpanel.add(placeholder("Dashboard"), "DASHBOARD");

        contentpanel.add(new BooksPanel(), "BOOKS");
        contentpanel.add(new MembersPanel(), "MEMBERS");

        contentpanel.add(placeholder("Membership Types"), "MEMBERSHIP");
        contentpanel.add(placeholder("Borrowing"), "BORROWING");
        contentpanel.add(placeholder("Overdue"), "OVERDUE");
        contentpanel.add(placeholder("Reservations"), "RESERVATIONS");
        contentpanel.add(placeholder("Fines"), "FINES");

        contentpanel.add(new ReportsPanel(), "REPORTS");

        contentpanel.add(placeholder("Accounts"), "ACCOUNTS");

        cardLayout.show(contentpanel, "DASHBOARD");
    }

    private JPanel placeholder(String title)
    {
        JPanel panel = new JPanel();

        JLabel label = new JLabel(
                title + " Page",
                SwingConstants.CENTER
        );

        label.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));

        panel.add(label);

        return panel;
    }
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarpanel = new javax.swing.JPanel();
        smalllibralogo = new javax.swing.JLabel();
        sidebarbooksbutton = new javax.swing.JButton();
        sidebarmembersbutton = new javax.swing.JButton();
        sidebarmembershipbutton = new javax.swing.JButton();
        sidebarborrowingbutton = new javax.swing.JButton();
        sidebaroverduebutton = new javax.swing.JButton();
        sidebarreservationsbutton = new javax.swing.JButton();
        sidebarfinesbutton = new javax.swing.JButton();
        sidebarreportsbutton7 = new javax.swing.JButton();
        sidebaraccountsbutton8 = new javax.swing.JButton();
        sidebardashboardbutton = new javax.swing.JButton();
        contentpanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        sidebarpanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        sidebarpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        smalllibralogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Small logo.png"))); // NOI18N
        sidebarpanel.add(smalllibralogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 170, 60));

        sidebarbooksbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarbooksbutton.setText("Books");
        sidebarbooksbutton.setFocusPainted(false);
        sidebarbooksbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarbooksbutton.addActionListener(this::sidebarbooksbuttonActionPerformed);
        sidebarpanel.add(sidebarbooksbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 160, 210, 40));

        sidebarmembersbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarmembersbutton.setText("Members");
        sidebarmembersbutton.setFocusPainted(false);
        sidebarmembersbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarmembersbutton.addActionListener(this::sidebarmembersbuttonActionPerformed);
        sidebarpanel.add(sidebarmembersbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 200, 210, 40));

        sidebarmembershipbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarmembershipbutton.setText("Membership Types");
        sidebarmembershipbutton.setFocusPainted(false);
        sidebarmembershipbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarmembershipbutton.addActionListener(this::sidebarmembershipbuttonActionPerformed);
        sidebarpanel.add(sidebarmembershipbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 240, 210, 40));

        sidebarborrowingbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarborrowingbutton.setText("Borrowing");
        sidebarborrowingbutton.setFocusPainted(false);
        sidebarborrowingbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarborrowingbutton.addActionListener(this::sidebarborrowingbuttonActionPerformed);
        sidebarpanel.add(sidebarborrowingbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 280, 210, 40));

        sidebaroverduebutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebaroverduebutton.setText("Overdue");
        sidebaroverduebutton.setFocusPainted(false);
        sidebaroverduebutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebaroverduebutton.addActionListener(this::sidebaroverduebuttonActionPerformed);
        sidebarpanel.add(sidebaroverduebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 320, 210, 40));

        sidebarreservationsbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarreservationsbutton.setText("Reservations");
        sidebarreservationsbutton.setFocusPainted(false);
        sidebarreservationsbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarreservationsbutton.addActionListener(this::sidebarreservationsbuttonActionPerformed);
        sidebarpanel.add(sidebarreservationsbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 360, 210, 40));

        sidebarfinesbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarfinesbutton.setText("Fines");
        sidebarfinesbutton.setFocusPainted(false);
        sidebarfinesbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarfinesbutton.addActionListener(this::sidebarfinesbuttonActionPerformed);
        sidebarpanel.add(sidebarfinesbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 400, 210, 40));

        sidebarreportsbutton7.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarreportsbutton7.setText("Reports");
        sidebarreportsbutton7.setFocusPainted(false);
        sidebarreportsbutton7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarreportsbutton7.addActionListener(this::sidebarreportsbutton7ActionPerformed);
        sidebarpanel.add(sidebarreportsbutton7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 440, 210, 40));

        sidebaraccountsbutton8.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebaraccountsbutton8.setText("Accounts");
        sidebaraccountsbutton8.setFocusPainted(false);
        sidebaraccountsbutton8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebaraccountsbutton8.addActionListener(this::sidebaraccountsbutton8ActionPerformed);
        sidebarpanel.add(sidebaraccountsbutton8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 660, 210, 40));
        
        sidebardashboardbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebardashboardbutton.setText("Dashboard");
        sidebardashboardbutton.setFocusPainted(false);
        sidebardashboardbutton.addActionListener(this::sidebardashboardbuttonActionPerformed);
        sidebarpanel.add(sidebardashboardbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 210, 40));

        getContentPane().add(sidebarpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 210, 700));

        getContentPane().add(contentpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(216, 0, 800, 700));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void sidebardashboardbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebardashboardbuttonActionPerformed
       cardLayout.show(contentpanel, "DASHBOARD");
    }//GEN-LAST:event_sidebardashboardbuttonActionPerformed

    private void sidebarbooksbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebarbooksbuttonActionPerformed
        cardLayout.show(contentpanel, "BOOKS");
    }//GEN-LAST:event_sidebarbooksbuttonActionPerformed

    private void sidebarmembersbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebarmembersbuttonActionPerformed
        cardLayout.show(contentpanel, "MEMBERS");
    }//GEN-LAST:event_sidebarmembersbuttonActionPerformed

    private void sidebarmembershipbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebarmembershipbuttonActionPerformed
        cardLayout.show(contentpanel, "MEMBERSHIP");
    }//GEN-LAST:event_sidebarmembershipbuttonActionPerformed

    private void sidebarborrowingbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebarborrowingbuttonActionPerformed
        cardLayout.show(contentpanel, "BORROWING");
    }//GEN-LAST:event_sidebarborrowingbuttonActionPerformed

    private void sidebaroverduebuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebaroverduebuttonActionPerformed
        cardLayout.show(contentpanel, "OVERDUE");
    }//GEN-LAST:event_sidebaroverduebuttonActionPerformed

    private void sidebarreservationsbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebarreservationsbuttonActionPerformed
        cardLayout.show(contentpanel, "RESERVATIONS");
    }//GEN-LAST:event_sidebarreservationsbuttonActionPerformed

    private void sidebarfinesbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebarfinesbuttonActionPerformed
        cardLayout.show(contentpanel, "FINES");
    }//GEN-LAST:event_sidebarfinesbuttonActionPerformed

    private void sidebarreportsbutton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebarreportsbutton7ActionPerformed
        cardLayout.show(contentpanel, "REPORTS");
    }//GEN-LAST:event_sidebarreportsbutton7ActionPerformed

    private void sidebaraccountsbutton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebaraccountsbutton8ActionPerformed
        showAccountsMenu();
    }//GEN-LAST:event_sidebaraccountsbutton8ActionPerformed
    
    private void changePasswordButtonActionPerformed(java.awt.event.ActionEvent evt)
    {
        javax.swing.JPasswordField currentPassword =
                new javax.swing.JPasswordField();

        javax.swing.JPasswordField newPassword =
                new javax.swing.JPasswordField();

        javax.swing.JPasswordField confirmPassword =
                new javax.swing.JPasswordField();

        Object[] fields = {
            "Current Password:", currentPassword,
            "New Password:", newPassword,
            "Confirm New Password:", confirmPassword
        };

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this,
                fields,
                "Change Password",
                javax.swing.JOptionPane.OK_CANCEL_OPTION
        );

        if (result != javax.swing.JOptionPane.OK_OPTION)
        {
            return;
        }

        String current = new String(currentPassword.getPassword());
        String newPass = new String(newPassword.getPassword());
        String confirm = new String(confirmPassword.getPassword());

        if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty())
        {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Please fill in all fields."
            );
            return;
        }

        if (!newPass.equals(confirm))
        {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "New passwords do not match."
            );
            return;
        }

        if (!userController.isValidPassword(newPass))
        {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Password must have at least 8 characters, "
                    + "one uppercase letter, one lowercase letter "
                    + "and one number."
            );
            return;
        }

        if (userController.changeOwnPassword(current, newPass))
        {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Password changed successfully!"
            );
        }
        else
        {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Current password is incorrect or password change failed."
            );
        }
    }

    private void logoutButtonActionPerformed(java.awt.event.ActionEvent evt)
    {
        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                javax.swing.JOptionPane.YES_NO_OPTION
        );

        if (choice == javax.swing.JOptionPane.YES_OPTION)
        {
            model.UserSession.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

       public static void main(String args[])
    {
        java.awt.EventQueue.invokeLater(() ->
        {
            new LoginFrame().setVisible(true);
        });
    }
    
        // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel contentpanel;
    private javax.swing.JButton sidebaraccountsbutton8;
    private javax.swing.JButton sidebarbooksbutton;
    private javax.swing.JButton sidebarborrowingbutton;
    private javax.swing.JButton sidebardashboardbutton;
    private javax.swing.JButton sidebarfinesbutton;
    private javax.swing.JButton sidebarmembersbutton;
    private javax.swing.JButton sidebarmembershipbutton;
    private javax.swing.JButton sidebaroverduebutton;
    private javax.swing.JButton sidebarreportsbutton7;
    private javax.swing.JButton sidebarreservationsbutton;
    private javax.swing.JPanel sidebarpanel;
    private javax.swing.JLabel smalllibralogo;
    // End of variables declaration//GEN-END:variables

    private void showAccountsMenu()
    {
        if (!model.UserSession.isAdmin())
        {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Access denied. Only administrators can manage accounts.",
                    "Permission Denied",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (isAccountsOpen)
        {
            return;
        }

        isAccountsOpen = true;

        javax.swing.JDialog dialog =
                new javax.swing.JDialog(this, "Manage Accounts", true);

        dialog.setDefaultCloseOperation(
                javax.swing.JDialog.DISPOSE_ON_CLOSE
        );

        AccountsPanel accountsPanel = new AccountsPanel();

        dialog.setContentPane(accountsPanel);

        dialog.addWindowListener(new java.awt.event.WindowAdapter()
        {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e)
            {
                isAccountsOpen = false;
            }
        });

        dialog.setSize(950, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
