package view;

import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;

public class ReportsPanel extends javax.swing.JPanel
{
    public ReportsPanel()
    {
        initComponents();
    }

    public JComboBox<String> getReportMonthCombo()
    {
        return jComboBox2;
    }

    public JButton getRefreshButton()
    {
        return reportsrefreshbutton4;
    }

    public JPanel getMostBorrowedBooksPanel()
    {
        return mostborrowedbookspanel1;
    }

    public JPanel getMostActiveMembersPanel()
    {
        return mostactivememberspanel;
    }

    public JTable getRecentActivityTable()
    {
        return recentactivitytable;
    }

    public void addRefreshListener(ActionListener listener)
    {
        reportsrefreshbutton4.addActionListener(listener);
    }

    public void addMonthFilterListener(ActionListener listener)
    {
        jComboBox2.addActionListener(listener);
    }

    public void addPrintMostBorrowedListener(ActionListener listener)
    {
        reportsrefreshbutton.addActionListener(listener);
    }

    public void addExportMostBorrowedListener(ActionListener listener)
    {
        reportsrefreshbutton1.addActionListener(listener);
    }

    public void addPrintMostActiveListener(ActionListener listener)
    {
        reportsrefreshbutton2.addActionListener(listener);
    }

    public void addExportMostActiveListener(ActionListener listener)
    {
        reportsrefreshbutton3.addActionListener(listener);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jComboBox1 = new javax.swing.JComboBox<>();
        reportstoppanel = new javax.swing.JPanel();
        reportsdescriptionlabel = new javax.swing.JLabel();
        reportslabel = new javax.swing.JLabel();
        viewreportslabel = new javax.swing.JLabel();
        reportsbottompanel = new javax.swing.JPanel();
        mostactivememberslabel = new javax.swing.JLabel();
        recentactivitylabel = new javax.swing.JLabel();
        mostborrowedbookslabel = new javax.swing.JLabel();
        mostactivememberspanel = new javax.swing.JPanel();
        mostborrowedbookspanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        recentactivitytable = new javax.swing.JTable();
        reportsrefreshbutton = new javax.swing.JButton();
        reportsrefreshbutton1 = new javax.swing.JButton();
        reportsrefreshbutton2 = new javax.swing.JButton();
        reportsrefreshbutton3 = new javax.swing.JButton();
        jComboBox2 = new javax.swing.JComboBox<>();
        reportsrefreshbutton4 = new javax.swing.JButton();

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reportstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportstoppanel.setOpaque(false);
        reportstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reportsdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        reportsdescriptionlabel.setText("Borrowing statistics and activity.");
        reportstoppanel.add(reportsdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 220, -1));

        reportslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        reportslabel.setForeground(new java.awt.Color(255, 255, 255));
        reportslabel.setText("Reports");
        reportstoppanel.add(reportslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 120, 30));

        add(reportstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        viewreportslabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        viewreportslabel.setForeground(new java.awt.Color(255, 255, 255));
        viewreportslabel.setText("View Reports");
        add(viewreportslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 150, 30));

        reportsbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportsbottompanel.setOpaque(false);
        reportsbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        mostactivememberslabel.setForeground(new java.awt.Color(255, 255, 255));
        mostactivememberslabel.setText("Most Active Members");
        reportsbottompanel.add(mostactivememberslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 270, 150, 30));

        recentactivitylabel.setForeground(new java.awt.Color(255, 255, 255));
        recentactivitylabel.setText("Recent Activity");
        reportsbottompanel.add(recentactivitylabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 10, 120, 30));

        mostborrowedbookslabel.setForeground(new java.awt.Color(255, 255, 255));
        mostborrowedbookslabel.setText("Most Borrowed Books");
        reportsbottompanel.add(mostborrowedbookslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 160, 30));

        mostactivememberspanel.setBackground(new java.awt.Color(255, 255, 255));
        mostactivememberspanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        mostactivememberspanel.setOpaque(false);
        reportsbottompanel.add(mostactivememberspanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 310, 360, 200));

        mostborrowedbookspanel1.setBackground(new java.awt.Color(255, 255, 255));
        mostborrowedbookspanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        mostborrowedbookspanel1.setOpaque(false);
        reportsbottompanel.add(mostborrowedbookspanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 360, 200));

        recentactivitytable.setBackground(new java.awt.Color(235, 235, 235));
        recentactivitytable.setForeground(new java.awt.Color(255, 255, 255));
        recentactivitytable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "User", "Action", "When"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        recentactivitytable.setOpaque(false);
        recentactivitytable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(recentactivitytable);

        reportsbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 50, 340, 460));

        reportsrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        reportsrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        reportsrefreshbutton.setText("Print");
        reportsrefreshbutton.setFocusPainted(false);
        reportsbottompanel.add(reportsrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 10, 90, 30));

        reportsrefreshbutton1.setBackground(new java.awt.Color(71, 85, 105));
        reportsrefreshbutton1.setForeground(new java.awt.Color(255, 255, 255));
        reportsrefreshbutton1.setText("Export");
        reportsrefreshbutton1.setFocusPainted(false);
        reportsbottompanel.add(reportsrefreshbutton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 10, 90, 30));

        reportsrefreshbutton2.setBackground(new java.awt.Color(71, 85, 105));
        reportsrefreshbutton2.setForeground(new java.awt.Color(255, 255, 255));
        reportsrefreshbutton2.setText("Print");
        reportsrefreshbutton2.setFocusPainted(false);
        reportsbottompanel.add(reportsrefreshbutton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 270, 90, 30));

        reportsrefreshbutton3.setBackground(new java.awt.Color(71, 85, 105));
        reportsrefreshbutton3.setForeground(new java.awt.Color(255, 255, 255));
        reportsrefreshbutton3.setText("Export");
        reportsrefreshbutton3.setFocusPainted(false);
        reportsbottompanel.add(reportsrefreshbutton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 270, 90, 30));

        add(reportsbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 760, 530));

        jComboBox2.setBackground(new java.awt.Color(71, 85, 105));
        jComboBox2.setForeground(new java.awt.Color(255, 255, 255));
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Default", "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December" }));
        add(jComboBox2, new org.netbeans.lib.awtextra.AbsoluteConstraints(576, 110, 100, 30));

        reportsrefreshbutton4.setBackground(new java.awt.Color(71, 85, 105));
        reportsrefreshbutton4.setForeground(new java.awt.Color(255, 255, 255));
        reportsrefreshbutton4.setText("Refresh");
        reportsrefreshbutton4.setFocusPainted(false);
        add(reportsrefreshbutton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel mostactivememberslabel;
    private javax.swing.JPanel mostactivememberspanel;
    private javax.swing.JLabel mostborrowedbookslabel;
    private javax.swing.JPanel mostborrowedbookspanel1;
    private javax.swing.JLabel recentactivitylabel;
    private javax.swing.JTable recentactivitytable;
    private javax.swing.JPanel reportsbottompanel;
    private javax.swing.JLabel reportsdescriptionlabel;
    private javax.swing.JLabel reportslabel;
    private javax.swing.JButton reportsrefreshbutton;
    private javax.swing.JButton reportsrefreshbutton1;
    private javax.swing.JButton reportsrefreshbutton2;
    private javax.swing.JButton reportsrefreshbutton3;
    private javax.swing.JButton reportsrefreshbutton4;
    private javax.swing.JPanel reportstoppanel;
    private javax.swing.JLabel viewreportslabel;
    // End of variables declaration//GEN-END:variables
}
