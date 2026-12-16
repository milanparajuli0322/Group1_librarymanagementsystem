package view;

import java.awt.event.ActionListener;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class OverduePanel extends javax.swing.JPanel
{
    public OverduePanel()
    {
        initComponents();

        overduetable.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "ID", "Member", "Book",
                    "Borrowed", "Due", "Days Late"
                }
        )
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        });

        overduetable.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );

        overduedescriptionlabel.setText(
                "Active loans that have passed their due date."
        );

        overduefromlabel.setText("Due From (yyyy-MM-dd):");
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
        setPreferredSize(new java.awt.Dimension(799, 699));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        overduebottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        overduebottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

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
        ));
        jScrollPane5.setViewportView(overduetable);

        overduebottompanel.add(jScrollPane5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 390));

        add(overduebottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, 760, 430));

        overduetoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        overduetoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        overduelabel.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        overduelabel.setText("Overdue");
        overduetoppanel.add(overduelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, -1, -1));

        overduedescriptionlabel.setText("loans past their due data.");
        overduetoppanel.add(overduedescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        add(overduetoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 100));

        overduelistlabel.setText("Overdue List");
        add(overduelistlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 130, -1, -1));

        overduetolabel.setText("To :");
        add(overduetolabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 160, -1, -1));

        overduefromlabel.setText("Due From(yyyy-mm-dd) :");
        add(overduefromlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 170, -1, 30));

        overduememberlabel.setText("Member");
        add(overduememberlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 170, -1, -1));

        overdueprintbutton.setText("Print");
        add(overdueprintbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 130, -1, -1));

        overdueexportbutton.setText("Export CSV");
        add(overdueexportbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 130, -1, -1));

        overdueclearbutton.setText("Clear");
        add(overdueclearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 160, -1, -1));

        overduerefreshbutton.setText("Refresh");
        add(overduerefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 130, -1, -1));
        add(overduefromfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 170, -1, -1));
        add(overduememberfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 160, -1, -1));
        add(overduetofield, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 160, -1, -1));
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
