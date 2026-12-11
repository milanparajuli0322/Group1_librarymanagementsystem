package view;

public class DashboardPanel extends javax.swing.JPanel 
{
    public DashboardPanel() 
    {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane2 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        dashboardtoppanel = new javax.swing.JPanel();
        dashboardlabel = new javax.swing.JLabel();
        dashboarddescriptionlabel = new javax.swing.JLabel();
        dashboardbottompanel = new javax.swing.JPanel();
        dashboarddescriptionlabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        dashboardmemberscard = new javax.swing.JPanel();
        dashboardbookscard = new javax.swing.JPanel();
        dashboardactiveloanscard = new javax.swing.JPanel();
        dashboardoverduecard = new javax.swing.JPanel();
        dashboardrefreshbutton = new javax.swing.JButton();

        jTextPane1.setBackground(new java.awt.Color(204, 204, 204));
        jScrollPane2.setViewportView(jTextPane1);

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dashboardtoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        dashboardtoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dashboardlabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        dashboardlabel.setText("Dashboard");
        dashboardtoppanel.add(dashboardlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 6, 164, 40));

        dashboarddescriptionlabel.setText("Overview of library.");
        dashboardtoppanel.add(dashboarddescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 52, 164, -1));

        add(dashboardtoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 14, 760, 80));

        dashboardbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        dashboardbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dashboarddescriptionlabel1.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        dashboarddescriptionlabel1.setText("Outstanding Fines");
        dashboardbottompanel.add(dashboarddescriptionlabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 164, -1));

        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel1.setForeground(new java.awt.Color(204, 51, 0));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 36, Short.MAX_VALUE)
        );

        dashboardbottompanel.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 140, -1, 40));

        add(dashboardbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 290, 760, 390));

        dashboardmemberscard.setBackground(new java.awt.Color(16, 185, 129));

        javax.swing.GroupLayout dashboardmemberscardLayout = new javax.swing.GroupLayout(dashboardmemberscard);
        dashboardmemberscard.setLayout(dashboardmemberscardLayout);
        dashboardmemberscardLayout.setHorizontalGroup(
            dashboardmemberscardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 170, Short.MAX_VALUE)
        );
        dashboardmemberscardLayout.setVerticalGroup(
            dashboardmemberscardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 130, Short.MAX_VALUE)
        );

        add(dashboardmemberscard, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 110, 170, 130));

        dashboardbookscard.setBackground(new java.awt.Color(245, 158, 11));

        javax.swing.GroupLayout dashboardbookscardLayout = new javax.swing.GroupLayout(dashboardbookscard);
        dashboardbookscard.setLayout(dashboardbookscardLayout);
        dashboardbookscardLayout.setHorizontalGroup(
            dashboardbookscardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 180, Short.MAX_VALUE)
        );
        dashboardbookscardLayout.setVerticalGroup(
            dashboardbookscardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 130, Short.MAX_VALUE)
        );

        add(dashboardbookscard, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 180, 130));

        dashboardactiveloanscard.setBackground(new java.awt.Color(99, 102, 241));

        javax.swing.GroupLayout dashboardactiveloanscardLayout = new javax.swing.GroupLayout(dashboardactiveloanscard);
        dashboardactiveloanscard.setLayout(dashboardactiveloanscardLayout);
        dashboardactiveloanscardLayout.setHorizontalGroup(
            dashboardactiveloanscardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 170, Short.MAX_VALUE)
        );
        dashboardactiveloanscardLayout.setVerticalGroup(
            dashboardactiveloanscardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 130, Short.MAX_VALUE)
        );

        add(dashboardactiveloanscard, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 110, 170, -1));

        dashboardoverduecard.setBackground(new java.awt.Color(239, 68, 68));

        javax.swing.GroupLayout dashboardoverduecardLayout = new javax.swing.GroupLayout(dashboardoverduecard);
        dashboardoverduecard.setLayout(dashboardoverduecardLayout);
        dashboardoverduecardLayout.setHorizontalGroup(
            dashboardoverduecardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 180, Short.MAX_VALUE)
        );
        dashboardoverduecardLayout.setVerticalGroup(
            dashboardoverduecardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 130, Short.MAX_VALUE)
        );

        add(dashboardoverduecard, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 110, -1, -1));

        dashboardrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        dashboardrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        dashboardrefreshbutton.setText("Refresh");
        dashboardrefreshbutton.setFocusPainted(false);
        add(dashboardrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 250, 90, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel dashboardactiveloanscard;
    private javax.swing.JPanel dashboardbookscard;
    private javax.swing.JPanel dashboardbottompanel;
    private javax.swing.JLabel dashboarddescriptionlabel;
    private javax.swing.JLabel dashboarddescriptionlabel1;
    private javax.swing.JLabel dashboardlabel;
    private javax.swing.JPanel dashboardmemberscard;
    private javax.swing.JPanel dashboardoverduecard;
    private javax.swing.JButton dashboardrefreshbutton;
    private javax.swing.JPanel dashboardtoppanel;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextPane jTextPane1;
    // End of variables declaration//GEN-END:variables
}
