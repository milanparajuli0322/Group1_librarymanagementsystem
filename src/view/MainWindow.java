package view;

import java.awt.CardLayout;
import java.awt.event.ActionListener;

public class MainWindow extends javax.swing.JFrame
{
    private final CardLayout cardLayout = new CardLayout();
    private Runnable stopTimeoutCallback;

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
        sidebarmembersbutton1.addActionListener(listener);
    }

    public void addMembershipListener(ActionListener listener)
    {
        sidebarmembershipbutton.addActionListener(listener);
    }

    public void addCategoriesListener(ActionListener listener)
    {
        sidebarcategoriesbutton.addActionListener(listener);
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
        sidebaraccountsbutton9.addActionListener(listener);
    }

    public void addSettingsListener(ActionListener listener)
    {
        sidebarsettingsbutton.addActionListener(listener);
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
        sidebaraccountsbutton9.setVisible(visible);
    }

    public void setSettingsButtonVisible(boolean visible)
    {
        sidebarsettingsbutton.setVisible(visible);
    }

    public void setStopTimeoutCallback(Runnable callback)
    {
        stopTimeoutCallback = callback;
    }

    public void stopSessionTimeout()
    {
        if (stopTimeoutCallback != null)
        {
            stopTimeoutCallback.run();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarpanel = new javax.swing.JPanel();
        smalllibralogo = new javax.swing.JLabel();
        sidebardashboardbutton = new javax.swing.JButton();
        sidebarbooksbutton = new javax.swing.JButton();
        sidebarcategoriesbutton = new javax.swing.JButton();
        sidebarmembershipbutton = new javax.swing.JButton();
        sidebarborrowingbutton = new javax.swing.JButton();
        sidebaroverduebutton = new javax.swing.JButton();
        sidebarreservationsbutton = new javax.swing.JButton();
        sidebarfinesbutton = new javax.swing.JButton();
        sidebarreportsbutton7 = new javax.swing.JButton();
        sidebarsettingsbutton = new javax.swing.JButton();
        sidebaraccountsbutton9 = new javax.swing.JButton();
        sidebarmembersbutton1 = new javax.swing.JButton();
        contentpanel = new BackgroundPanel("/images/MainWallpaper.png");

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
        sidebarpanel.add(sidebardashboardbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 210, 40));

        sidebarbooksbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarbooksbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarbooksbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarbooksbutton.setText("Books");
        sidebarbooksbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarbooksbutton.setFocusPainted(false);
        sidebarbooksbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarbooksbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 160, 210, 40));

        sidebarcategoriesbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarcategoriesbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarcategoriesbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarcategoriesbutton.setText("Categories");
        sidebarcategoriesbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarcategoriesbutton.setFocusPainted(false);
        sidebarcategoriesbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarcategoriesbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 200, 210, 40));

        sidebarmembershipbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarmembershipbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarmembershipbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarmembershipbutton.setText("Membership Types");
        sidebarmembershipbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarmembershipbutton.setFocusPainted(false);
        sidebarmembershipbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarmembershipbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 280, 210, 40));

        sidebarborrowingbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarborrowingbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarborrowingbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarborrowingbutton.setText("Borrowings");
        sidebarborrowingbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarborrowingbutton.setFocusPainted(false);
        sidebarborrowingbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarborrowingbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 320, 210, 40));

        sidebaroverduebutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebaroverduebutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebaroverduebutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebaroverduebutton.setText("Overdues");
        sidebaroverduebutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebaroverduebutton.setFocusPainted(false);
        sidebaroverduebutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebaroverduebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 360, 210, 40));

        sidebarreservationsbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarreservationsbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarreservationsbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarreservationsbutton.setText("Reservations");
        sidebarreservationsbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarreservationsbutton.setFocusPainted(false);
        sidebarreservationsbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarreservationsbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 400, 210, 40));

        sidebarfinesbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarfinesbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarfinesbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarfinesbutton.setText("Fines");
        sidebarfinesbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarfinesbutton.setFocusPainted(false);
        sidebarfinesbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarfinesbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 480, 210, 40));

        sidebarreportsbutton7.setBackground(new java.awt.Color(30, 41, 59));
        sidebarreportsbutton7.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarreportsbutton7.setForeground(new java.awt.Color(255, 255, 255));
        sidebarreportsbutton7.setText("Reports");
        sidebarreportsbutton7.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarreportsbutton7.setFocusPainted(false);
        sidebarreportsbutton7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarreportsbutton7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 440, 210, 40));

        sidebarsettingsbutton.setBackground(new java.awt.Color(30, 41, 59));
        sidebarsettingsbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarsettingsbutton.setForeground(new java.awt.Color(255, 255, 255));
        sidebarsettingsbutton.setText("Settings");
        sidebarsettingsbutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarsettingsbutton.setFocusPainted(false);
        sidebarsettingsbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarsettingsbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 610, 210, 40));

        sidebaraccountsbutton9.setBackground(new java.awt.Color(30, 41, 59));
        sidebaraccountsbutton9.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebaraccountsbutton9.setForeground(new java.awt.Color(255, 255, 255));
        sidebaraccountsbutton9.setText("Accounts");
        sidebaraccountsbutton9.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebaraccountsbutton9.setFocusPainted(false);
        sidebaraccountsbutton9.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebaraccountsbutton9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 650, 210, 40));

        sidebarmembersbutton1.setBackground(new java.awt.Color(30, 41, 59));
        sidebarmembersbutton1.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sidebarmembersbutton1.setForeground(new java.awt.Color(255, 255, 255));
        sidebarmembersbutton1.setText("Members");
        sidebarmembersbutton1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 15, 1, 1));
        sidebarmembersbutton1.setFocusPainted(false);
        sidebarmembersbutton1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        sidebarpanel.add(sidebarmembersbutton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 240, 210, 40));

        getContentPane().add(sidebarpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 210, 710));

        contentpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().add(contentpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(206, 0, 810, 700));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel contentpanel;
    private javax.swing.JButton sidebaraccountsbutton9;
    private javax.swing.JButton sidebarbooksbutton;
    private javax.swing.JButton sidebarborrowingbutton;
    private javax.swing.JButton sidebarcategoriesbutton;
    private javax.swing.JButton sidebardashboardbutton;
    private javax.swing.JButton sidebarfinesbutton;
    private javax.swing.JButton sidebarmembersbutton1;
    private javax.swing.JButton sidebarmembershipbutton;
    private javax.swing.JButton sidebaroverduebutton;
    private javax.swing.JPanel sidebarpanel;
    private javax.swing.JButton sidebarreportsbutton7;
    private javax.swing.JButton sidebarreservationsbutton;
    private javax.swing.JButton sidebarsettingsbutton;
    private javax.swing.JLabel smalllibralogo;
    // End of variables declaration//GEN-END:variables
}
