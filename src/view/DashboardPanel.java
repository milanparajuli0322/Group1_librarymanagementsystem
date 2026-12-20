package view;

import java.awt.event.ActionListener;
import javax.swing.JPanel;

public class DashboardPanel extends javax.swing.JPanel
{
    public DashboardPanel()
    {
        initComponents();
    }

    public JPanel getDashboardBookscard()
    {
        return dashboardbookscard;
    }

    public JPanel getDashboardMemberscard()
    {
        return dashboardmemberscard;
    }

    public JPanel getDashboardActiveloanscard()
    {
        return dashboardactiveloanscard;
    }

    public JPanel getDashboardOverduecard()
    {
        return dashboardoverduecard;
    }

    public void addRefreshListener(ActionListener listener)
    {
        dashboardrefreshbutton.addActionListener(listener);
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
        dashboardfinespanel = new javax.swing.JPanel();
        dashboardmemberscard = new javax.swing.JPanel();
        dashboardbookscard = new javax.swing.JPanel();
        dashboardactiveloanscard = new javax.swing.JPanel();
        dashboardoverduecard = new javax.swing.JPanel();
        dashboardrefreshbutton = new javax.swing.JButton();

        jTextPane1.setBackground(new java.awt.Color(204, 204, 204));
        jScrollPane2.setViewportView(jTextPane1);

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dashboardtoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        dashboardtoppanel.setOpaque(false);
        dashboardtoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dashboardlabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        dashboardlabel.setForeground(new java.awt.Color(255, 255, 255));
        dashboardlabel.setText("Dashboard");
        dashboardtoppanel.add(dashboardlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 164, 40));

        dashboarddescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        dashboarddescriptionlabel.setText("Overview of library.");
        dashboardtoppanel.add(dashboarddescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 164, -1));

        add(dashboardtoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 14, 760, 80));

        dashboardbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        dashboardbottompanel.setOpaque(false);
        dashboardbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dashboarddescriptionlabel1.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        dashboarddescriptionlabel1.setForeground(new java.awt.Color(255, 255, 255));
        dashboarddescriptionlabel1.setText("Outstanding Fines");
        dashboardbottompanel.add(dashboarddescriptionlabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 164, -1));

        dashboardfinespanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        dashboardfinespanel.setForeground(new java.awt.Color(255, 255, 255));
        dashboardfinespanel.setOpaque(false);

        javax.swing.GroupLayout dashboardfinespanelLayout = new javax.swing.GroupLayout(dashboardfinespanel);
        dashboardfinespanel.setLayout(dashboardfinespanelLayout);
        dashboardfinespanelLayout.setHorizontalGroup(
            dashboardfinespanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        dashboardfinespanelLayout.setVerticalGroup(
            dashboardfinespanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 36, Short.MAX_VALUE)
        );

        dashboardbottompanel.add(dashboardfinespanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 140, -1, 40));

        add(dashboardbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 290, 760, 390));

        dashboardmemberscard.setBackground(new java.awt.Color(16, 185, 129));
        dashboardmemberscard.setForeground(new java.awt.Color(255, 255, 255));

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
        dashboardbookscard.setForeground(new java.awt.Color(255, 255, 255));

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
        dashboardactiveloanscard.setForeground(new java.awt.Color(255, 255, 255));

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
        dashboardoverduecard.setForeground(new java.awt.Color(255, 255, 255));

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
    private javax.swing.JPanel dashboardfinespanel;
    private javax.swing.JLabel dashboardlabel;
    private javax.swing.JPanel dashboardmemberscard;
    private javax.swing.JPanel dashboardoverduecard;
    private javax.swing.JButton dashboardrefreshbutton;
    private javax.swing.JPanel dashboardtoppanel;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextPane jTextPane1;
    // End of variables declaration//GEN-END:variables
}
