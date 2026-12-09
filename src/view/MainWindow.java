package view;

import controller.MainWindowController;
import java.awt.CardLayout;
import java.awt.event.ActionListener;

public class MainWindow extends javax.swing.JFrame
{
    private final CardLayout cardLayout = new CardLayout();
    private final MainWindowController mainWindowController;

    public MainWindow()
    {
        this(model.UserSession.getCurrentUser());
    }

    public MainWindow(model.User user)
    {
        if (user != null)
        {
            model.UserSession.setCurrentUser(user);
        }

        initComponents();

        mainWindowController = new MainWindowController(this);

        setLocationRelativeTo(null);
    }

    public void addDashboardListener(ActionListener listener)
    {
        sidebardashboardbutton.addActionListener(listener);
    }

    public void addBooksListener(ActionListener listener)
    {
        sidebarbooksbutton.addActionListener(listener);
    }

    public void addMembersListener(ActionListener listener)
    {
        sidebarmembersbutton.addActionListener(listener);
    }

    public void addMembershipListener(ActionListener listener)
    {
        sidebarmembershipbutton.addActionListener(listener);
    }

    public void addBorrowingListener(ActionListener listener)
    {
        sidebarborrowingbutton.addActionListener(listener);
    }

    public void addOverdueListener(ActionListener listener)
    {
        sidebaroverduebutton.addActionListener(listener);
    }

    public void addReservationsListener(ActionListener listener)
    {
        sidebarreservationsbutton.addActionListener(listener);
    }

    public void addFinesListener(ActionListener listener)
    {
        sidebarfinesbutton.addActionListener(listener);
    }

    public void addReportsListener(ActionListener listener)
    {
        sidebarreportsbutton7.addActionListener(listener);
    }

    public void addAccountsListener(ActionListener listener)
    {
        sidebaraccountsbutton8.addActionListener(listener);
    }

    public void showPage(String page)
    {
        cardLayout.show(contentpanel, page);
    }

    public void setContentLayout()
    {
        contentpanel.setLayout(cardLayout);
    }

    public javax.swing.JPanel getContentPanel()
    {
        return contentpanel;
    }

    public void setAccountsButtonVisible(boolean visible)
    {
        sidebaraccountsbutton8.setVisible(visible);
    }

    private void sidebardashboardbuttonActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebarbooksbuttonActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebarmembersbuttonActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebarmembershipbuttonActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebarborrowingbuttonActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebaroverduebuttonActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebarreservationsbuttonActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebarfinesbuttonActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebarreportsbutton7ActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    private void sidebaraccountsbutton8ActionPerformed(java.awt.event.ActionEvent evt)
    {
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarpanel = new javax.swing.JPanel();
        smalllibralogo = new javax.swing.JLabel();
        sidebardashboardbutton = new javax.swing.JButton();
        sidebarbooksbutton = new javax.swing.JButton();
        sidebarmembersbutton = new javax.swing.JButton();
        sidebarmembershipbutton = new javax.swing.JButton();
        sidebarborrowingbutton = new javax.swing.JButton();
        sidebaroverduebutton = new javax.swing.JButton();
        sidebarreservationsbutton = new javax.swing.JButton();
        sidebarfinesbutton = new javax.swing.JButton();
        sidebarreportsbutton7 = new javax.swing.JButton();
        sidebaraccountsbutton8 = new javax.swing.JButton();
        contentpanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        sidebarpanel.setBackground(new java.awt.Color(30, 41, 59));
        sidebarpanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        sidebarpanel.setForeground(new java.awt.Color(255, 255, 255));
        sidebarpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        smalllibralogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Small logo.png"))); // NOI18N
        sidebarpanel.add(smalllibralogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 170, 60));

        sidebardashboardbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebardashboardbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebardashboardbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebardashboardbutton.setText("Dashboard");
        sidebardashboardbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebardashboardbutton.setFocusPainted(false);
        sidebardashboardbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebardashboardbutton.addActionListener(this::sidebardashboardbuttonActionPerformed);
        sidebarpanel.add(sidebardashboardbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 210, 40));

        sidebarbooksbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarbooksbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarbooksbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarbooksbutton.setText("Books");
        sidebarbooksbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarbooksbutton.setFocusPainted(false);
        sidebarbooksbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarbooksbutton.addActionListener(this::sidebarbooksbuttonActionPerformed);
        sidebarpanel.add(sidebarbooksbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 160, 210, 40));

        sidebarmembersbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarmembersbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarmembersbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarmembersbutton.setText("Members");
        sidebarmembersbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarmembersbutton.setFocusPainted(false);
        sidebarmembersbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarmembersbutton.addActionListener(this::sidebarmembersbuttonActionPerformed);
        sidebarpanel.add(sidebarmembersbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 200, 210, 40));

        sidebarmembershipbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarmembershipbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarmembershipbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarmembershipbutton.setText("Membership Types");
        sidebarmembershipbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarmembershipbutton.setFocusPainted(false);
        sidebarmembershipbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarmembershipbutton.addActionListener(this::sidebarmembershipbuttonActionPerformed);
        sidebarpanel.add(sidebarmembershipbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 240, 210, 40));

        sidebarborrowingbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarborrowingbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarborrowingbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarborrowingbutton.setText("Borrowing");
        sidebarborrowingbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarborrowingbutton.setFocusPainted(false);
        sidebarborrowingbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarborrowingbutton.addActionListener(this::sidebarborrowingbuttonActionPerformed);
        sidebarpanel.add(sidebarborrowingbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 280, 210, 40));

        sidebaroverduebutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebaroverduebutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebaroverduebutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebaroverduebutton.setText("Overdue");
        sidebaroverduebutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebaroverduebutton.setFocusPainted(false);
        sidebaroverduebutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebaroverduebutton.addActionListener(this::sidebaroverduebuttonActionPerformed);
        sidebarpanel.add(sidebaroverduebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 320, 210, 40));

        sidebarreservationsbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarreservationsbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarreservationsbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarreservationsbutton.setText("Reservations");
        sidebarreservationsbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarreservationsbutton.setFocusPainted(false);
        sidebarreservationsbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarreservationsbutton.addActionListener(this::sidebarreservationsbuttonActionPerformed);
        sidebarpanel.add(sidebarreservationsbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 360, 210, 40));

        sidebarfinesbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarfinesbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarfinesbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarfinesbutton.setText("Fines");
        sidebarfinesbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarfinesbutton.setFocusPainted(false);
        sidebarfinesbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarfinesbutton.addActionListener(this::sidebarfinesbuttonActionPerformed);
        sidebarpanel.add(sidebarfinesbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 400, 210, 40));

        sidebarreportsbutton7.setBackground(new java.awt.Color(30, 41, 59));
        sidebarreportsbutton7.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarreportsbutton7.setForeground(new java.awt.Color(255, 255, 255));
        sidebarreportsbutton7.setText("Reports");
        sidebarreportsbutton7.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarreportsbutton7.setFocusPainted(false);
        sidebarreportsbutton7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarreportsbutton7.addActionListener(this::sidebarreportsbutton7ActionPerformed);
        sidebarpanel.add(sidebarreportsbutton7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 440, 210, 40));

        sidebaraccountsbutton8.setBackground(new java.awt.Color(30, 41, 59));
        sidebaraccountsbutton8.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebaraccountsbutton8.setForeground(new java.awt.Color(255, 255, 255));
        sidebaraccountsbutton8.setText("Accounts");
        sidebaraccountsbutton8.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebaraccountsbutton8.setFocusPainted(false);
        sidebaraccountsbutton8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebaraccountsbutton8.addActionListener(this::sidebaraccountsbutton8ActionPerformed);
        sidebarpanel.add(sidebaraccountsbutton8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 650, 210, 40));

        getContentPane().add(sidebarpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 210, 700));

        contentpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().add(contentpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(216, 0, 800, 700));

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
    private javax.swing.JPanel sidebarpanel;
    private javax.swing.JButton sidebarreportsbutton7;
    private javax.swing.JButton sidebarreservationsbutton;
    private javax.swing.JLabel smalllibralogo;
    // End of variables declaration//GEN-END:variables
}
