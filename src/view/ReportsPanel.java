package view;

public class ReportsPanel extends javax.swing.JPanel 
{
    public ReportsPanel() 
    {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jComboBox1 = new javax.swing.JComboBox<>();
        reportstoppanel = new javax.swing.JPanel();
        reportsdescriptionlabel = new javax.swing.JLabel();
        reportslabel = new javax.swing.JLabel();
        viewreportslabel = new javax.swing.JLabel();
        reportsrefreshbutton = new javax.swing.JButton();
        reportsbottompanel = new javax.swing.JPanel();
        mostactivememberslabel = new javax.swing.JLabel();
        recentactivitylabel = new javax.swing.JLabel();
        mostborrowedbookslabel = new javax.swing.JLabel();
        mostactivememberspanel = new javax.swing.JPanel();
        mostborrowedbookspanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        recentactivitytable = new javax.swing.JTable();

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reportstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reportsdescriptionlabel.setText("Borrowing statistics and activity.");
        reportstoppanel.add(reportsdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 220, -1));

        reportslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        reportslabel.setText("Reports");
        reportstoppanel.add(reportslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 120, 30));

        add(reportstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        viewreportslabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        viewreportslabel.setText("View Reports");
        add(viewreportslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, 150, 40));

        reportsrefreshbutton.setText("Refresh");
<<<<<<< HEAD
        add(reportsrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 120, 90, 30));
=======
        reportsrefreshbutton.setFocusPainted(false);
        add(reportsrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));
>>>>>>> 2ac8193 (fix : maintain clean code principles and remove unused codes)

        reportsbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportsbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        mostactivememberslabel.setFont(new java.awt.Font("Liberation Sans", 1, 15)); // NOI18N
        mostactivememberslabel.setText("Most Active Members");
        reportsbottompanel.add(mostactivememberslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, 190, 30));

        recentactivitylabel.setFont(new java.awt.Font("Liberation Sans", 1, 15)); // NOI18N
        recentactivitylabel.setText("Recent Activity");
        reportsbottompanel.add(recentactivitylabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 10, 160, 30));

        mostborrowedbookslabel.setFont(new java.awt.Font("Liberation Sans", 1, 15)); // NOI18N
        mostborrowedbookslabel.setText("Most Borrowed Books");
        reportsbottompanel.add(mostborrowedbookslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 190, 30));

        mostactivememberspanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportsbottompanel.add(mostactivememberspanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 280, 360, 210));

        mostborrowedbookspanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportsbottompanel.add(mostborrowedbookspanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 360, 210));

        recentactivitytable.setBackground(new java.awt.Color(235, 235, 235));
        recentactivitytable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Action", "When"
            }
        ));
        jScrollPane1.setViewportView(recentactivitytable);

        reportsbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 40, 340, 210));

        add(reportsbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, 760, 500));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> jComboBox1;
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
    private javax.swing.JPanel reportstoppanel;
    private javax.swing.JLabel viewreportslabel;
    // End of variables declaration//GEN-END:variables
}
