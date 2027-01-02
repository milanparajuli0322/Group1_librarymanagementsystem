package view;

import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class MembersPanel extends javax.swing.JPanel
{
    public MembersPanel()
    {
        initComponents();
    }

    public JTable getMembersTable()
    {
        return memberstable;
    }

    public void setMembersTableModel(DefaultTableModel model)
    {
        memberstable.setModel(model);
    }

    public void addMemberListener(ActionListener listener)
    {
        membersaddbutton.addActionListener(listener);
    }

    public void editMemberListener(ActionListener listener)
    {
        memberseditbutton.addActionListener(listener);
    }

    public void deleteMemberListener(ActionListener listener)
    {
        membersdeletebutton.addActionListener(listener);
    }

    public void refreshMemberListener(ActionListener listener)
    {
        membersrefreshbutton.addActionListener(listener);
    }

    public void addFilterChangeListener(ActionListener listener)
    {
        membersfiltercombobox.addActionListener(listener);
    }

    public void addSortChangeListener(ActionListener listener)
    {
        memberssortcombobox.addActionListener(listener);
    }

    public void addSearchListener(ActionListener listener)
    {
        memberssearchbutton.addActionListener(listener);
        memberssearchtextfield.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener)
    {
        membersclearbutton.addActionListener(listener);
    }

    public void addMemberTableListener(MouseListener listener)
    {
        memberstable.addMouseListener(listener);
    }

    public void addSearchFieldClickListener(MouseListener listener)
    {
        memberssearchtextfield.addMouseListener(listener);
    }

    public String getSelectedFilter()
    {
        Object value = membersfiltercombobox.getSelectedItem();
        return value == null ? "Filter" : value.toString().trim();
    }

    public String getSelectedSort()
    {
        Object value = memberssortcombobox.getSelectedItem();
        return value == null ? "Sort" : value.toString().trim();
    }

    public String getSearchText()
    {
        return memberssearchtextfield.getText().trim();
    }

    public void clearFilters()
    {
        memberssearchtextfield.setText("");
        membersfiltercombobox.setSelectedIndex(0);
        memberssortcombobox.setSelectedIndex(0);
    }

    public void addSuspendReactivateListener(ActionListener listener)
    {
        memberssuspendbutton.addActionListener(listener);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        memberssearchbutton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        memberstable = new javax.swing.JTable();
        membersclearbutton = new javax.swing.JButton();
        memberssuspendbutton = new javax.swing.JButton();
        membersdeletebutton = new javax.swing.JButton();
        memberseditbutton = new javax.swing.JButton();
        membersaddbutton = new javax.swing.JButton();
        membersrefreshbutton = new javax.swing.JButton();
        memberssearchtextfield = new javax.swing.JTextField();
        memberdirectorylabel = new javax.swing.JLabel();
        memberstoppanel = new javax.swing.JPanel();
        membersdescriptionlabel = new javax.swing.JLabel();
        memberslabel = new javax.swing.JLabel();
        membersbottompanel = new javax.swing.JPanel();
        membersfiltercombobox = new javax.swing.JComboBox<>();
        memberssortcombobox = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        memberssearchbutton.setBackground(new java.awt.Color(71, 85, 105));
        memberssearchbutton.setForeground(new java.awt.Color(255, 255, 255));
        memberssearchbutton.setText("Search");
        memberssearchbutton.setFocusPainted(false);
        add(memberssearchbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 150, 90, 30));

        memberstable.setForeground(new java.awt.Color(255, 255, 255));
        memberstable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Member ID", "Name", "Email", "Phone", "Address", "Type", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        memberstable.setOpaque(false);
        memberstable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(memberstable);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 217, 720, 440));

        membersclearbutton.setBackground(new java.awt.Color(71, 85, 105));
        membersclearbutton.setForeground(new java.awt.Color(255, 255, 255));
        membersclearbutton.setText("Clear");
        membersclearbutton.setFocusPainted(false);
        add(membersclearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 150, 90, 30));

        memberssuspendbutton.setBackground(new java.awt.Color(71, 85, 105));
        memberssuspendbutton.setForeground(new java.awt.Color(255, 255, 255));
        memberssuspendbutton.setText("Suspend/Reactivate");
        memberssuspendbutton.setFocusPainted(false);
        add(memberssuspendbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 110, 170, 30));

        membersdeletebutton.setBackground(new java.awt.Color(71, 85, 105));
        membersdeletebutton.setForeground(new java.awt.Color(255, 255, 255));
        membersdeletebutton.setText("Delete");
        membersdeletebutton.setFocusPainted(false);
        add(membersdeletebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 110, 90, 30));

        memberseditbutton.setBackground(new java.awt.Color(71, 85, 105));
        memberseditbutton.setForeground(new java.awt.Color(255, 255, 255));
        memberseditbutton.setText("Edit");
        memberseditbutton.setFocusPainted(false);
        add(memberseditbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 110, 90, 30));

        membersaddbutton.setBackground(new java.awt.Color(71, 85, 105));
        membersaddbutton.setForeground(new java.awt.Color(255, 255, 255));
        membersaddbutton.setText("+Add");
        membersaddbutton.setFocusPainted(false);
        add(membersaddbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 110, 90, 30));

        membersrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        membersrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        membersrefreshbutton.setText("Refresh");
        membersrefreshbutton.setFocusPainted(false);
        add(membersrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));

        memberssearchtextfield.setBackground(new java.awt.Color(71, 85, 105));
        memberssearchtextfield.setForeground(new java.awt.Color(255, 255, 255));
        memberssearchtextfield.setCaretColor(new java.awt.Color(255, 255, 255));
        add(memberssearchtextfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(255, 150, 320, 30));

        memberdirectorylabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        memberdirectorylabel.setForeground(new java.awt.Color(255, 255, 255));
        memberdirectorylabel.setText("Member Directory");
        add(memberdirectorylabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, 30));

        memberstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        memberstoppanel.setOpaque(false);
        memberstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        membersdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        membersdescriptionlabel.setText("Register and manage members.");
        memberstoppanel.add(membersdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        memberslabel.setBackground(new java.awt.Color(204, 204, 204));
        memberslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        memberslabel.setForeground(new java.awt.Color(255, 255, 255));
        memberslabel.setText("Members");
        memberstoppanel.add(memberslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 150, 30));

        add(memberstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        membersbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        membersbottompanel.setOpaque(false);
        membersbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        add(membersbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 760, 480));

        membersfiltercombobox.setBackground(new java.awt.Color(71, 85, 105));
        membersfiltercombobox.setForeground(new java.awt.Color(255, 255, 255));
        membersfiltercombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Filter", "Membership Type", "Account Status" }));
        add(membersfiltercombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 110, 30));

        memberssortcombobox.setBackground(new java.awt.Color(71, 85, 105));
        memberssortcombobox.setForeground(new java.awt.Color(255, 255, 255));
        memberssortcombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sort", "Name A-Z", "Name Z-A", "Date Newest", "Date Oldest" }));
        add(memberssortcombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 150, 100, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel memberdirectorylabel;
    private javax.swing.JButton membersaddbutton;
    private javax.swing.JPanel membersbottompanel;
    private javax.swing.JButton membersclearbutton;
    private javax.swing.JButton membersdeletebutton;
    private javax.swing.JLabel membersdescriptionlabel;
    private javax.swing.JButton memberseditbutton;
    private javax.swing.JComboBox<String> membersfiltercombobox;
    private javax.swing.JLabel memberslabel;
    private javax.swing.JButton membersrefreshbutton;
    private javax.swing.JButton memberssearchbutton;
    private javax.swing.JTextField memberssearchtextfield;
    private javax.swing.JComboBox<String> memberssortcombobox;
    private javax.swing.JButton memberssuspendbutton;
    private javax.swing.JTable memberstable;
    private javax.swing.JPanel memberstoppanel;
    // End of variables declaration//GEN-END:variables
}
