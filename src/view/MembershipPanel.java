package view;

import java.awt.event.ActionListener;
import javax.swing.table.DefaultTableModel;

public class MembershipPanel extends javax.swing.JPanel
{
    public MembershipPanel()
    {
        initComponents();
    }

    public javax.swing.JTable getMembershipTable()
    {
        return membershiptable;
    }

    public void setMembershipTableModel(DefaultTableModel model)
    {
        membershiptable.setModel(model);
    }

    public void addMembershipListener(ActionListener listener)
    {
        membershipaddbutton.addActionListener(listener);
    }

    public void editMembershipListener(ActionListener listener)
    {
        membershipeditbutton.addActionListener(listener);
    }

    public void deleteMembershipListener(ActionListener listener)
    {
        membershipdeletebutton.addActionListener(listener);
    }

    public void refreshMembershipListener(ActionListener listener)
    {
        membeshiprefreshbutton.addActionListener(listener);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        membershiptoppanel = new javax.swing.JPanel();
        membershiplabel = new javax.swing.JLabel();
        membershipdescriptionlabel = new javax.swing.JLabel();
        membershipbottompanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        membershiptable = new javax.swing.JTable();
        membershipdeletebutton = new javax.swing.JButton();
        membershipaddbutton = new javax.swing.JButton();
        membeshiprefreshbutton = new javax.swing.JButton();
        membershipplanslabel = new javax.swing.JLabel();
        membershipeditbutton = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        membershiptoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        membershiptoppanel.setOpaque(false);
        membershiptoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        membershiplabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        membershiplabel.setForeground(new java.awt.Color(255, 255, 255));
        membershiplabel.setText("Membership Types");
        membershiptoppanel.add(membershiplabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        membershipdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        membershipdescriptionlabel.setText("Configure borrow limits and loan periods.");
        membershiptoppanel.add(membershipdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 290, -1));

        add(membershiptoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        membershipbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        membershipbottompanel.setOpaque(false);
        membershipbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        membershiptable.setForeground(new java.awt.Color(255, 255, 255));
        membershiptable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Type", "Borrow limit", "Loan days"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        membershiptable.setOpaque(false);
        membershiptable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(membershiptable);

        membershipbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 490));

        add(membershipbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, 760, 530));

        membershipdeletebutton.setBackground(new java.awt.Color(71, 85, 105));
        membershipdeletebutton.setForeground(new java.awt.Color(255, 255, 255));
        membershipdeletebutton.setText("Delete");
        membershipdeletebutton.setFocusPainted(false);
        add(membershipdeletebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 110, -1, 30));

        membershipaddbutton.setBackground(new java.awt.Color(71, 85, 105));
        membershipaddbutton.setForeground(new java.awt.Color(255, 255, 255));
        membershipaddbutton.setText("+Add");
        membershipaddbutton.setFocusPainted(false);
        add(membershipaddbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 110, -1, 30));

        membeshiprefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        membeshiprefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        membeshiprefreshbutton.setText("Refresh");
        membeshiprefreshbutton.setFocusPainted(false);
        add(membeshiprefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 110, -1, 30));

        membershipplanslabel.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        membershipplanslabel.setForeground(new java.awt.Color(255, 255, 255));
        membershipplanslabel.setText("Membership Plans");
        add(membershipplanslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, 30));

        membershipeditbutton.setBackground(new java.awt.Color(71, 85, 105));
        membershipeditbutton.setForeground(new java.awt.Color(255, 255, 255));
        membershipeditbutton.setText("Edit");
        membershipeditbutton.setFocusPainted(false);
        add(membershipeditbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 110, -1, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton membershipaddbutton;
    private javax.swing.JPanel membershipbottompanel;
    private javax.swing.JButton membershipdeletebutton;
    private javax.swing.JLabel membershipdescriptionlabel;
    private javax.swing.JButton membershipeditbutton;
    private javax.swing.JLabel membershiplabel;
    private javax.swing.JLabel membershipplanslabel;
    private javax.swing.JTable membershiptable;
    private javax.swing.JPanel membershiptoppanel;
    private javax.swing.JButton membeshiprefreshbutton;
    // End of variables declaration//GEN-END:variables
}
