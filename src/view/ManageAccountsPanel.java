package view;

import model.User;
import java.util.List;
import java.awt.event.ActionListener;
import javax.swing.table.DefaultTableModel;

public class ManageAccountsPanel extends javax.swing.JPanel
{
    public ManageAccountsPanel()
    {
        initComponents();
    }

    public void addAddListener(ActionListener listener)
    {
        manageaccountsaddbutton.addActionListener(listener);
    }

    public void addEditListener(ActionListener listener)
    {
        manageaccountseditbutton.addActionListener(listener);
    }

    public void addDeleteListener(ActionListener listener)
    {
        manageaccountsdeletebutton.addActionListener(listener);
    }

    public void addRefreshListener(ActionListener listener)
    {
        manageaccountsrefreshbutton.addActionListener(listener);
    }

    public void setUsers(List<User> users)
    {
        DefaultTableModel model =
                (DefaultTableModel) manageaccountstable.getModel();

        model.setRowCount(0);

        for (User user : users)
        {
            model.addRow(new Object[]
            {
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
            });
        }
    }

    public User getSelectedUser()
    {
        int selectedRow = manageaccountstable.getSelectedRow();

        if (selectedRow == -1)
        {
            return null;
        }

        int modelRow = manageaccountstable.convertRowIndexToModel(selectedRow);

        return new User(
                Integer.parseInt(manageaccountstable.getModel().getValueAt(modelRow, 0).toString()),
                manageaccountstable.getModel().getValueAt(modelRow, 1).toString(),
                manageaccountstable.getModel().getValueAt(modelRow, 2).toString(),
                "",
                manageaccountstable.getModel().getValueAt(modelRow, 3).toString(),
                manageaccountstable.getModel().getValueAt(modelRow, 4).toString()
        );
    }

    public int getSelectedUserId()
    {
        User user = getSelectedUser();

        return user == null ? -1 : user.getId();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        manageuseraccountslabel = new javax.swing.JLabel();
        manageaccountstoppanel = new javax.swing.JPanel();
        manageaccountslabel = new javax.swing.JLabel();
        manageaccountsbottomPanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        manageaccountstable = new javax.swing.JTable();
        manageaccountsdeletebutton = new javax.swing.JButton();
        manageaccountseditbutton = new javax.swing.JButton();
        manageaccountsaddbutton = new javax.swing.JButton();
        manageaccountsrefreshbutton = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        manageuseraccountslabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        manageuseraccountslabel.setText("Manage user accounts");
        add(manageuseraccountslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 230, -1));

        manageaccountstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        manageaccountstoppanel.setPreferredSize(new java.awt.Dimension(780, 46));
        manageaccountstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        manageaccountslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        manageaccountslabel.setText("Manage Accounts");
        manageaccountstoppanel.add(manageaccountslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        add(manageaccountstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        manageaccountsbottomPanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        manageaccountsbottomPanel.setPreferredSize(new java.awt.Dimension(780, 500));
        manageaccountsbottomPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        manageaccountstable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Username", "Email", "Role", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(manageaccountstable);

        manageaccountsbottomPanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 480));

        add(manageaccountsbottomPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, 760, 520));

        manageaccountsdeletebutton.setBackground(new java.awt.Color(71, 85, 105));
        manageaccountsdeletebutton.setForeground(new java.awt.Color(255, 255, 255));
        manageaccountsdeletebutton.setText("Delete");
        manageaccountsdeletebutton.setFocusPainted(false);
        add(manageaccountsdeletebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 110, 90, 30));

        manageaccountseditbutton.setBackground(new java.awt.Color(71, 85, 105));
        manageaccountseditbutton.setForeground(new java.awt.Color(255, 255, 255));
        manageaccountseditbutton.setText("Edit");
        manageaccountseditbutton.setFocusPainted(false);
        add(manageaccountseditbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 110, 90, 30));

        manageaccountsaddbutton.setBackground(new java.awt.Color(71, 85, 105));
        manageaccountsaddbutton.setForeground(new java.awt.Color(255, 255, 255));
        manageaccountsaddbutton.setText("+Add");
        manageaccountsaddbutton.setFocusPainted(false);
        add(manageaccountsaddbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 110, 90, 30));

        manageaccountsrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        manageaccountsrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        manageaccountsrefreshbutton.setText("Refresh");
        manageaccountsrefreshbutton.setFocusPainted(false);
        add(manageaccountsrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton manageaccountsaddbutton;
    private javax.swing.JPanel manageaccountsbottomPanel;
    private javax.swing.JButton manageaccountsdeletebutton;
    private javax.swing.JButton manageaccountseditbutton;
    private javax.swing.JLabel manageaccountslabel;
    private javax.swing.JButton manageaccountsrefreshbutton;
    private javax.swing.JTable manageaccountstable;
    private javax.swing.JPanel manageaccountstoppanel;
    private javax.swing.JLabel manageuseraccountslabel;
    // End of variables declaration//GEN-END:variables
}
