package view;

import java.awt.event.ActionListener;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.table.DefaultTableModel;

public class BorrowingPanel extends javax.swing.JPanel
{
    public BorrowingPanel()
    {
        initComponents();

        borrowingstatuscombobox.setModel(
                new javax.swing.DefaultComboBoxModel<>(
                        new String[]{"All", "Borrowed"}
                )
        );

        borrowingtabel.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "ID", "Member", "Book",
                    "Borrowed", "Due", "Status"
                }
        )
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        });

        borrowingtabel.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );
    }

    public JTable getBorrowingTable()
    {
        return borrowingtabel;
    }

    public JTextField getMemberFilterField()
    {
        return borrowingmembertextfield;
    }

    public JTextField getFromDateField()
    {
        return borrowingmemberfromfield;
    }

    public JTextField getToDateField()
    {
        return borrowingmembertofield;
    }

    public JComboBox<String> getStatusComboBox()
    {
        return borrowingstatuscombobox;
    }

    public void addIssueListener(ActionListener listener)
    {
        borrowingissuebutton.addActionListener(listener);
    }

    public void addReturnListener(ActionListener listener)
    {
        borrowingreturnbutton.addActionListener(listener);
    }

    public void addRefreshListener(ActionListener listener)
    {
        borrowingrefreshbutton.addActionListener(listener);
    }

    public void addExportListener(ActionListener listener)
    {
        borrowingexportbutton.addActionListener(listener);
    }

    public void addPrintListener(ActionListener listener)
    {
        borrowingprintbutton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener)
    {
        borrowingclearbutton.addActionListener(listener);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        borrowingbuttompanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        borrowingtabel = new javax.swing.JTable();
        borrowingtoppanel = new javax.swing.JPanel();
        borrowingdescriptionlabel = new javax.swing.JLabel();
        borrowinglabel = new javax.swing.JLabel();
        borrowingandreturnslabel = new javax.swing.JLabel();
        borrowingmemberlabel = new javax.swing.JLabel();
        borrowingtolabel = new javax.swing.JLabel();
        borrowingstatuslabel = new javax.swing.JLabel();
        borrowingfromlabel = new javax.swing.JLabel();
        borrowingstatuscombobox = new javax.swing.JComboBox<>();
        borrowingmemberfromfield = new javax.swing.JTextField();
        borrowingmembertofield = new javax.swing.JTextField();
        borrowingmembertextfield = new javax.swing.JTextField();
        borrowingrefreshbutton = new javax.swing.JButton();
        borrowingprintbutton = new javax.swing.JButton();
        borrowingexportbutton = new javax.swing.JButton();
        borrowingreturnbutton = new javax.swing.JButton();
        borrowingissuebutton = new javax.swing.JButton();
        borrowingclearbutton = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        borrowingbuttompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        borrowingbuttompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        borrowingtabel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Member", "Book", "Borrowed", "Due", "Status"
            }
        ));
        jScrollPane1.setViewportView(borrowingtabel);

        borrowingbuttompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 400));

        add(borrowingbuttompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 240, 760, 440));

        borrowingtoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        borrowingtoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        borrowingdescriptionlabel.setText("issue and return books");
        borrowingtoppanel.add(borrowingdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, -1, 20));

        borrowinglabel.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        borrowinglabel.setText("Borrowing");
        borrowingtoppanel.add(borrowinglabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 170, 50));

        add(borrowingtoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 100));

        borrowingandreturnslabel.setText("Borrowing and Returns");
        add(borrowingandreturnslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 140, -1, 20));

        borrowingmemberlabel.setText("Member :");
        add(borrowingmemberlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 190, -1, 20));

        borrowingtolabel.setText("To :");
        add(borrowingtolabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 190, -1, 20));

        borrowingstatuslabel.setText("Status : ");
        add(borrowingstatuslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 190, -1, 20));

        borrowingfromlabel.setText("From(yyyyy-mm-dd) :");
        add(borrowingfromlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 190, -1, 20));

        borrowingstatuscombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Item 2", "Item 3", "Item 4" }));
        add(borrowingstatuscombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 190, -1, -1));
        add(borrowingmemberfromfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 190, -1, -1));
        add(borrowingmembertofield, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 190, -1, -1));
        add(borrowingmembertextfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 190, -1, -1));

        borrowingrefreshbutton.setText("Refresh");
        add(borrowingrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 140, -1, -1));

        borrowingprintbutton.setText("Print");
        add(borrowingprintbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 140, -1, -1));

        borrowingexportbutton.setText("Export CSV");
        add(borrowingexportbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 140, -1, -1));

        borrowingreturnbutton.setText("Return");
        add(borrowingreturnbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 140, -1, -1));

        borrowingissuebutton.setText("+Issue");
        add(borrowingissuebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 140, -1, -1));

        borrowingclearbutton.setText("Clear");
        add(borrowingclearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 190, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel borrowingandreturnslabel;
    private javax.swing.JPanel borrowingbuttompanel;
    private javax.swing.JButton borrowingclearbutton;
    private javax.swing.JLabel borrowingdescriptionlabel;
    private javax.swing.JButton borrowingexportbutton;
    private javax.swing.JLabel borrowingfromlabel;
    private javax.swing.JButton borrowingissuebutton;
    private javax.swing.JLabel borrowinglabel;
    private javax.swing.JTextField borrowingmemberfromfield;
    private javax.swing.JLabel borrowingmemberlabel;
    private javax.swing.JTextField borrowingmembertextfield;
    private javax.swing.JTextField borrowingmembertofield;
    private javax.swing.JButton borrowingprintbutton;
    private javax.swing.JButton borrowingrefreshbutton;
    private javax.swing.JButton borrowingreturnbutton;
    private javax.swing.JComboBox<String> borrowingstatuscombobox;
    private javax.swing.JLabel borrowingstatuslabel;
    private javax.swing.JTable borrowingtabel;
    private javax.swing.JLabel borrowingtolabel;
    private javax.swing.JPanel borrowingtoppanel;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
