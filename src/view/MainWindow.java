package view;

import java.awt.CardLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainWindow extends javax.swing.JFrame 
{
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainWindow.class.getName());

    public MainWindow() 
    {
        initComponents();
        setupPages();
        setLocationRelativeTo(null);
    }
    
    private final CardLayout cardLayout = new CardLayout();

    private JPanel placeholder(String title) 
    {
        JPanel p = new JPanel(new java.awt.BorderLayout());
        p.add(new JLabel(title + " (coming soon)", SwingConstants.CENTER));
        return p;
    }

    private void setupPages() 
    {
        contentpanel.setLayout(cardLayout);
        contentpanel.add(placeholder("Dashboard"), "DASHBOARD");
<<<<<<< HEAD
        contentpanel.add(placeholder("Books"), "BOOKS");
        contentpanel.add(placeholder("Members"), "MEMBERS");
=======
        contentpanel.add(new BooksPanel(), "BOOKS");
        contentpanel.add(new MembersPanel(), "MEMBERS");
>>>>>>> 2ac8193 (fix : maintain clean code principles and remove unused codes)
        contentpanel.add(placeholder("Membership Types"), "MEMBERSHIP");
        contentpanel.add(placeholder("Borrowing"), "BORROWING");
        contentpanel.add(placeholder("Overdue"), "OVERDUE");
        contentpanel.add(placeholder("Reservations"), "RESERVATIONS");
        contentpanel.add(placeholder("Fines"), "FINES");
        contentpanel.add(new ReportsPanel(), "REPORTS");
        contentpanel.add(placeholder("Accounts"), "ACCOUNTS");
        cardLayout.show(contentpanel, "DASHBOARD");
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
        sidebardashboardbutton9 = new javax.swing.JButton();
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

        sidebardashboardbutton9.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebardashboardbutton9.setText("Dashboard");
        sidebardashboardbutton9.setFocusPainted(false);
        sidebardashboardbutton9.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebardashboardbutton9.addActionListener(this::sidebardashboardbutton9ActionPerformed);
        sidebarpanel.add(sidebardashboardbutton9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 210, 40));

        getContentPane().add(sidebarpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 210, 700));

        contentpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().add(contentpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(216, 0, 800, 700));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void sidebardashboardbutton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sidebardashboardbutton9ActionPerformed
       cardLayout.show(contentpanel, "DASHBOARD");
    }//GEN-LAST:event_sidebardashboardbutton9ActionPerformed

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
        javax.swing.JOptionPane.showMessageDialog(this, "Accounts");
    }//GEN-LAST:event_sidebaraccountsbutton8ActionPerformed

    public static void main(String args[]) 
    {
        java.awt.EventQueue.invokeLater(() -> new MainWindow().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel contentpanel;
    private javax.swing.JButton sidebaraccountsbutton8;
    private javax.swing.JButton sidebarbooksbutton;
    private javax.swing.JButton sidebarborrowingbutton;
    private javax.swing.JButton sidebardashboardbutton9;
    private javax.swing.JButton sidebarfinesbutton;
    private javax.swing.JButton sidebarmembersbutton;
    private javax.swing.JButton sidebarmembershipbutton;
    private javax.swing.JButton sidebaroverduebutton;
    private javax.swing.JPanel sidebarpanel;
    private javax.swing.JButton sidebarreportsbutton7;
    private javax.swing.JButton sidebarreservationsbutton;
    private javax.swing.JLabel smalllibralogo;
    // End of variables declaration//GEN-END:variables
}
