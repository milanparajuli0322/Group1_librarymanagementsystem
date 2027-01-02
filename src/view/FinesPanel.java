package view;

import java.awt.event.ActionListener;
import javax.swing.JTable;

public class FinesPanel extends javax.swing.JPanel
{
    public FinesPanel()
    {
        initComponents();
    }

    public JTable getFinesTable()
    {
        return finestable;
    }

    public void addRefreshListener(ActionListener listener)
    {
        finesrefreshbutton.addActionListener(listener);
    }

    public void addRecordPaymentListener(ActionListener listener)
    {
        finesrecordbutton.addActionListener(listener);
    }

    public void addViewHistoryListener(ActionListener listener)
    {
        finesviewbutton.addActionListener(listener);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        finestoppanel = new javax.swing.JPanel();
        finesdescriptionlabel = new javax.swing.JLabel();
        fineslabel = new javax.swing.JLabel();
        finesandpaymentslabel = new javax.swing.JLabel();
        finesviewbutton = new javax.swing.JButton();
        finesrecordbutton = new javax.swing.JButton();
        finesrefreshbutton = new javax.swing.JButton();
        finesbottompanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        finestable = new javax.swing.JTable();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        finestoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        finestoppanel.setForeground(new java.awt.Color(255, 255, 255));
        finestoppanel.setOpaque(false);
        finestoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        finesdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        finesdescriptionlabel.setText("Overdue charges and payments.");
        finestoppanel.add(finesdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        fineslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        fineslabel.setForeground(new java.awt.Color(255, 255, 255));
        fineslabel.setText("Fines");
        finestoppanel.add(fineslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        add(finestoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        finesandpaymentslabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        finesandpaymentslabel.setForeground(new java.awt.Color(255, 255, 255));
        finesandpaymentslabel.setText("Fines and payments");
        add(finesandpaymentslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, -1, -1));

        finesviewbutton.setBackground(new java.awt.Color(71, 85, 105));
        finesviewbutton.setForeground(new java.awt.Color(255, 255, 255));
        finesviewbutton.setText("View history");
        finesviewbutton.setFocusPainted(false);
        add(finesviewbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 110, 120, 30));

        finesrecordbutton.setBackground(new java.awt.Color(71, 85, 105));
        finesrecordbutton.setForeground(new java.awt.Color(255, 255, 255));
        finesrecordbutton.setText("+Record Payment");
        finesrecordbutton.setFocusPainted(false);
        add(finesrecordbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 110, 160, 30));

        finesrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        finesrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        finesrefreshbutton.setText("Refresh");
        finesrefreshbutton.setFocusPainted(false);
        add(finesrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));

        finesbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        finesbottompanel.setOpaque(false);
        finesbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jScrollPane1.setOpaque(false);

        finestable.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        finestable.setForeground(new java.awt.Color(255, 255, 255));
        finestable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Member", "Reason", "Total", "Paid", "Outstanding", "Status", "Created"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        finestable.setOpaque(false);
        finestable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(finestable);

        finesbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 480));

        add(finesbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, 760, 520));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel finesandpaymentslabel;
    private javax.swing.JPanel finesbottompanel;
    private javax.swing.JLabel finesdescriptionlabel;
    private javax.swing.JLabel fineslabel;
    private javax.swing.JButton finesrecordbutton;
    private javax.swing.JButton finesrefreshbutton;
    private javax.swing.JTable finestable;
    private javax.swing.JPanel finestoppanel;
    private javax.swing.JButton finesviewbutton;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
