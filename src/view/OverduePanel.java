package view;

import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import javax.swing.JTable;
import javax.swing.JTextField;

public class OverduePanel extends javax.swing.JPanel
{
    public OverduePanel()
    {
        initComponents();
    }

    public JTable getOverdueTable()
    {
        return overduetable;
    }

    public JTextField getMemberFilterField()
    {
        return overduememberfield;
    }

    public JTextField getFromDateField()
    {
        return overduefromfield;
    }

    public JTextField getToDateField()
    {
        return overduetofield;
    }

    public void addMemberFilterClickListener(MouseListener listener)
    {
        overduememberfield.addMouseListener(listener);
    }

    public void addFromDateClickListener(MouseListener listener)
    {
        overduefromfield.addMouseListener(listener);
    }

    public void addToDateClickListener(MouseListener listener)
    {
        overduetofield.addMouseListener(listener);
    }

    public void addRefreshListener(ActionListener listener)
    {
        overduerefreshbutton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener)
    {
        overdueclearbutton.addActionListener(listener);
    }

    public void addExportListener(ActionListener listener)
    {
        overdueexportbutton.addActionListener(listener);
    }

    public void addPrintListener(ActionListener listener)
    {
        overdueprintbutton.addActionListener(listener);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jEditorPane1 = new javax.swing.JEditorPane();
        jLayeredPane1 = new javax.swing.JLayeredPane();
        jLabel4 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        overduebottompanel = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        overduetable = new javax.swing.JTable();
        overduetoppanel = new javax.swing.JPanel();
        overduelabel = new javax.swing.JLabel();
        overduedescriptionlabel = new javax.swing.JLabel();
        overduelistlabel = new javax.swing.JLabel();
        overduetolabel = new javax.swing.JLabel();
        overduefromlabel = new javax.swing.JLabel();
        overduememberlabel = new javax.swing.JLabel();
        overdueprintbutton = new javax.swing.JButton();
        overdueexportbutton = new javax.swing.JButton();
        overdueclearbutton = new javax.swing.JButton();
        overduerefreshbutton = new javax.swing.JButton();
        overduefromfield = new javax.swing.JTextField();
        overduememberfield = new javax.swing.JTextField();
        overduetofield = new javax.swing.JTextField();

        jScrollPane1.setViewportView(jEditorPane1);

        javax.swing.GroupLayout jLayeredPane1Layout = new javax.swing.GroupLayout(jLayeredPane1);
        jLayeredPane1.setLayout(jLayeredPane1Layout);
        jLayeredPane1Layout.setHorizontalGroup(
            jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jLayeredPane1Layout.setVerticalGroup(
            jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        jLabel4.setText("jLabel4");

        jPanel3.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(799, 699));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        overduebottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        overduebottompanel.setOpaque(false);
        overduebottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        overduetable.setForeground(new java.awt.Color(255, 255, 255));
        overduetable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Member", "Book", "Borrowed", "Due", "Days Late", "Fine"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        overduetable.setOpaque(false);
        overduetable.getTableHeader().setReorderingAllowed(false);
        jScrollPane5.setViewportView(overduetable);

        overduebottompanel.add(jScrollPane5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 440));

        add(overduebottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 760, 480));

        overduetoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        overduetoppanel.setOpaque(false);
        overduetoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        overduelabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        overduelabel.setForeground(new java.awt.Color(255, 255, 255));
        overduelabel.setText("Overdues");
        overduetoppanel.add(overduelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        overduedescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        overduedescriptionlabel.setText("Loans past their due data.");
        overduetoppanel.add(overduedescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        add(overduetoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        overduelistlabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        overduelistlabel.setForeground(new java.awt.Color(255, 255, 255));
        overduelistlabel.setText("Overdue List");
        add(overduelistlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 120, 30));

        overduetolabel.setForeground(new java.awt.Color(255, 255, 255));
        overduetolabel.setText("To :");
        add(overduetolabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 150, -1, 30));

        overduefromlabel.setForeground(new java.awt.Color(255, 255, 255));
        overduefromlabel.setText("Due From(yyyy-mm-dd) :");
        add(overduefromlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 150, -1, 30));

        overduememberlabel.setForeground(new java.awt.Color(255, 255, 255));
        overduememberlabel.setText("Member :");
        add(overduememberlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 70, 30));

        overdueprintbutton.setBackground(new java.awt.Color(71, 85, 105));
        overdueprintbutton.setForeground(new java.awt.Color(255, 255, 255));
        overdueprintbutton.setText("Print");
        overdueprintbutton.setFocusPainted(false);
        add(overdueprintbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 110, -1, 30));

        overdueexportbutton.setBackground(new java.awt.Color(71, 85, 105));
        overdueexportbutton.setForeground(new java.awt.Color(255, 255, 255));
        overdueexportbutton.setText("Export CSV");
        overdueexportbutton.setFocusPainted(false);
        add(overdueexportbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 110, -1, 30));

        overdueclearbutton.setBackground(new java.awt.Color(71, 85, 105));
        overdueclearbutton.setForeground(new java.awt.Color(255, 255, 255));
        overdueclearbutton.setText("Clear");
        overdueclearbutton.setFocusPainted(false);
        add(overdueclearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 150, 90, 30));

        overduerefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        overduerefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        overduerefreshbutton.setText("Refresh");
        overduerefreshbutton.setFocusPainted(false);
        add(overduerefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));

        overduefromfield.setBackground(new java.awt.Color(71, 85, 105));
        overduefromfield.setForeground(new java.awt.Color(255, 255, 255));
        overduefromfield.setCaretColor(new java.awt.Color(255, 255, 255));
        add(overduefromfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 150, 140, 30));

        overduememberfield.setBackground(new java.awt.Color(71, 85, 105));
        overduememberfield.setForeground(new java.awt.Color(255, 255, 255));
        overduememberfield.setCaretColor(new java.awt.Color(255, 255, 255));
        add(overduememberfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 150, 100, 30));

        overduetofield.setBackground(new java.awt.Color(71, 85, 105));
        overduetofield.setForeground(new java.awt.Color(255, 255, 255));
        overduetofield.setCaretColor(new java.awt.Color(255, 255, 255));
        add(overduetofield, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 150, 130, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JEditorPane jEditorPane1;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLayeredPane jLayeredPane1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JPanel overduebottompanel;
    private javax.swing.JButton overdueclearbutton;
    private javax.swing.JLabel overduedescriptionlabel;
    private javax.swing.JButton overdueexportbutton;
    private javax.swing.JTextField overduefromfield;
    private javax.swing.JLabel overduefromlabel;
    private javax.swing.JLabel overduelabel;
    private javax.swing.JLabel overduelistlabel;
    private javax.swing.JTextField overduememberfield;
    private javax.swing.JLabel overduememberlabel;
    private javax.swing.JButton overdueprintbutton;
    private javax.swing.JButton overduerefreshbutton;
    private javax.swing.JTable overduetable;
    private javax.swing.JTextField overduetofield;
    private javax.swing.JLabel overduetolabel;
    private javax.swing.JPanel overduetoppanel;
    // End of variables declaration//GEN-END:variables
}
