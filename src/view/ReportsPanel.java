package view;

public class ReportsPanel extends javax.swing.JPanel
{
    public ReportsPanel()
    {
        initComponents();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents()
    {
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

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"Item 1", "Item 2", "Item 3", "Item 4"}
        ));

        setBackground(new java.awt.Color(255, 255, 255));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reportstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reportsdescriptionlabel.setText("Borrowing statistics and activity.");
        reportstoppanel.add(
                reportsdescriptionlabel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 220, -1)
        );

        reportslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30));
        reportslabel.setText("Reports");
        reportstoppanel.add(
                reportslabel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 120, 30)
        );

        add(
                reportstoppanel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80)
        );

        viewreportslabel.setFont(new java.awt.Font("Liberation Sans", 0, 18));
        viewreportslabel.setText("View Reports");
        add(
                viewreportslabel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 150, 30)
        );

        reportsrefreshbutton.setText("Refresh");
        reportsrefreshbutton.setFocusPainted(false);
        add(
                reportsrefreshbutton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30)
        );

        reportsbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportsbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        mostactivememberslabel.setFont(new java.awt.Font("Liberation Sans", 1, 15));
        mostactivememberslabel.setText("Most Active Members");
        reportsbottompanel.add(
                mostactivememberslabel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 260, 190, 30)
        );

        recentactivitylabel.setFont(new java.awt.Font("Liberation Sans", 1, 15));
        recentactivitylabel.setText("Recent Activity");
        reportsbottompanel.add(
                recentactivitylabel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 10, 160, 30)
        );

        mostborrowedbookslabel.setFont(new java.awt.Font("Liberation Sans", 1, 15));
        mostborrowedbookslabel.setText("Most Borrowed Books");
        reportsbottompanel.add(
                mostborrowedbookslabel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 190, 30)
        );

        mostactivememberspanel.setBackground(new java.awt.Color(255, 255, 255));
        mostactivememberspanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportsbottompanel.add(
                mostactivememberspanel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 290, 360, 230)
        );

        mostborrowedbookspanel1.setBackground(new java.awt.Color(255, 255, 255));
        mostborrowedbookspanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reportsbottompanel.add(
                mostborrowedbookspanel1,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 360, 220)
        );

        recentactivitytable.setBackground(new java.awt.Color(235, 235, 235));
        recentactivitytable.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{
                    {null, null},
                    {null, null},
                    {null, null},
                    {null, null}
                },
                new String[]{
                    "Action", "When"
                }
        ));

        jScrollPane1.setViewportView(recentactivitytable);

        reportsbottompanel.add(
                jScrollPane1,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 40, 340, 220)
        );

        add(
                reportsbottompanel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 760, 530)
        );
    }
    // </editor-fold>//GEN-END:initComponents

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
