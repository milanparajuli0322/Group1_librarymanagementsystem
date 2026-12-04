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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {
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

        smalllibralogo.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/images/Small logo.png")
                )
        );

        sidebarpanel.add(
                smalllibralogo,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 170, 60)
        );

        sidebardashboardbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebardashboardbutton.setText("Dashboard");
        sidebardashboardbutton.setFocusPainted(false);
        sidebardashboardbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebardashboardbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 210, 40)
        );

        sidebarbooksbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebarbooksbutton.setText("Books");
        sidebarbooksbutton.setFocusPainted(false);
        sidebarbooksbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebarbooksbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 160, 210, 40)
        );

        sidebarmembersbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebarmembersbutton.setText("Members");
        sidebarmembersbutton.setFocusPainted(false);
        sidebarmembersbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebarmembersbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 200, 210, 40)
        );

        sidebarmembershipbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebarmembershipbutton.setText("Membership Types");
        sidebarmembershipbutton.setFocusPainted(false);
        sidebarmembershipbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebarmembershipbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 240, 210, 40)
        );

        sidebarborrowingbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebarborrowingbutton.setText("Borrowing");
        sidebarborrowingbutton.setFocusPainted(false);
        sidebarborrowingbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebarborrowingbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 280, 210, 40)
        );

        sidebaroverduebutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebaroverduebutton.setText("Overdue");
        sidebaroverduebutton.setFocusPainted(false);
        sidebaroverduebutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebaroverduebutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 320, 210, 40)
        );

        sidebarreservationsbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebarreservationsbutton.setText("Reservations");
        sidebarreservationsbutton.setFocusPainted(false);
        sidebarreservationsbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebarreservationsbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 360, 210, 40)
        );

        sidebarfinesbutton.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebarfinesbutton.setText("Fines");
        sidebarfinesbutton.setFocusPainted(false);
        sidebarfinesbutton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebarfinesbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 400, 210, 40)
        );

        sidebarreportsbutton7.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebarreportsbutton7.setText("Reports");
        sidebarreportsbutton7.setFocusPainted(false);
        sidebarreportsbutton7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebarreportsbutton7,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 440, 210, 40)
        );

        sidebaraccountsbutton8.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        sidebaraccountsbutton8.setText("Accounts");
        sidebaraccountsbutton8.setFocusPainted(false);
        sidebaraccountsbutton8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        sidebarpanel.add(
                sidebaraccountsbutton8,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 660, 210, 40)
        );

        getContentPane().add(
                sidebarpanel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 210, 700)
        );

        contentpanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        getContentPane().add(
                contentpanel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(216, 0, 800, 700)
        );

        pack();
    }
    // </editor-fold>//GEN-END:initComponents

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
}
