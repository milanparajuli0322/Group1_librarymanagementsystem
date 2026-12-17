package view;

import java.awt.event.ActionListener;

public class AccountsPanel extends javax.swing.JPanel 
{
    public AccountsPanel() {
        initComponents();
    }
    
    public void addManageAccountsListener(ActionListener listener)
    {
        accountsmanageaccountsbutton.addActionListener(listener);
    }

    public void addChangePasswordListener(ActionListener listener)
    {
        accountschhangepasswordbutton.addActionListener(listener);
    }

    public void addLogoutListener(ActionListener listener)
    {
        accountslogoutbutton.addActionListener(listener);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        accountsbottompanel = new javax.swing.JPanel();
        accountslogoutbutton = new javax.swing.JButton();
        accountschhangepasswordbutton = new javax.swing.JButton();
        accountsmanageaccountsbutton = new javax.swing.JButton();
        accountsoptionslabel = new javax.swing.JLabel();
        accountstoppanel = new javax.swing.JPanel();
        accountslabel = new javax.swing.JLabel();
        accountdescriptionlabel = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        accountsbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        accountsbottompanel.setForeground(new java.awt.Color(204, 204, 204));
        accountsbottompanel.setOpaque(false);
        accountsbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        accountslogoutbutton.setBackground(new java.awt.Color(30, 41, 59));
        accountslogoutbutton.setForeground(new java.awt.Color(255, 255, 255));
        accountslogoutbutton.setText("Logout");
        accountslogoutbutton.setFocusPainted(false);
        accountsbottompanel.add(accountslogoutbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 40, 160, 30));

        accountschhangepasswordbutton.setBackground(new java.awt.Color(71, 85, 105));
        accountschhangepasswordbutton.setForeground(new java.awt.Color(255, 255, 255));
        accountschhangepasswordbutton.setText("Change Password");
        accountschhangepasswordbutton.setFocusPainted(false);
        accountsbottompanel.add(accountschhangepasswordbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 160, 30));

        accountsmanageaccountsbutton.setBackground(new java.awt.Color(71, 85, 105));
        accountsmanageaccountsbutton.setForeground(new java.awt.Color(255, 255, 255));
        accountsmanageaccountsbutton.setText("Manage Accounts");
        accountsmanageaccountsbutton.setFocusPainted(false);
        accountsbottompanel.add(accountsmanageaccountsbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 40, 160, 30));

        accountsoptionslabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        accountsoptionslabel.setForeground(new java.awt.Color(255, 255, 255));
        accountsoptionslabel.setText("Options :");
        accountsbottompanel.add(accountsoptionslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        add(accountsbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 310, 540, 120));

        accountstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        accountstoppanel.setForeground(new java.awt.Color(204, 204, 204));
        accountstoppanel.setOpaque(false);
        accountstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        accountslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        accountslabel.setForeground(new java.awt.Color(255, 255, 255));
        accountslabel.setText("Accounts");
        accountstoppanel.add(accountslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        accountdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        accountdescriptionlabel.setText("Manage system and profile.");
        accountstoppanel.add(accountdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 200, -1));

        add(accountstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel accountdescriptionlabel;
    private javax.swing.JPanel accountsbottompanel;
    private javax.swing.JButton accountschhangepasswordbutton;
    private javax.swing.JLabel accountslabel;
    private javax.swing.JButton accountslogoutbutton;
    private javax.swing.JButton accountsmanageaccountsbutton;
    private javax.swing.JLabel accountsoptionslabel;
    private javax.swing.JPanel accountstoppanel;
    // End of variables declaration//GEN-END:variables
}
