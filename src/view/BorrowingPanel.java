package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class BorrowingPanel extends javax.swing.JPanel
{
    private JLabel noResultsLabel;

    public BorrowingPanel()
    {
        initComponents();

        borrowingstatuscombobox.setModel(
                new javax.swing.DefaultComboBoxModel<>(
                        new String[]{"All", "Borrowed"}
                )
        );

        borrowingtable.setModel(new DefaultTableModel(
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

        borrowingtable.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );

        noResultsLabel = new JLabel(
                "No results found",
                SwingConstants.CENTER
        );

        noResultsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        noResultsLabel.setForeground(Color.GRAY);
        noResultsLabel.setOpaque(false);
        noResultsLabel.setVisible(false);

        borrowingbottompanel.add(
                noResultsLabel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        20, 190, 720, 40
                )
        );
    }

    public void setNoResultsVisible(boolean visible)
    {
        noResultsLabel.setVisible(visible);
        noResultsLabel.repaint();
    }

    public JTable getBorrowingTable()
    {
        return borrowingtable;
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

        borrowingbottompanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        borrowingtable = new javax.swing.JTable();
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

        borrowingbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        borrowingbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        borrowingtable.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(borrowingtable);

        borrowingbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 440));

        add(borrowingbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 760, 480));

        borrowingtoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        borrowingtoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        borrowingdescriptionlabel.setText("Issue and return books");
        borrowingtoppanel.add(borrowingdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, 20));

        borrowinglabel.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        borrowinglabel.setText("Borrowing");
        borrowingtoppanel.add(borrowinglabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 170, 40));

        add(borrowingtoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        borrowingandreturnslabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        borrowingandreturnslabel.setText("Borrowing and Returns");
        add(borrowingandreturnslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, 30));

        borrowingmemberlabel.setText("Member :");
        add(borrowingmemberlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, -1, 30));

        borrowingtolabel.setText("To :");
        add(borrowingtolabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 150, -1, 30));

        borrowingstatuslabel.setText("Status : ");
        add(borrowingstatuslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 150, -1, 30));

        borrowingfromlabel.setText("From(yyyyy-mm-dd) :");
        add(borrowingfromlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 150, -1, 30));

        borrowingstatuscombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Borrowed" }));
        add(borrowingstatuscombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 150, 80, 30));
        add(borrowingmemberfromfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 150, 90, 30));
        add(borrowingmembertofield, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 150, 80, 30));
        add(borrowingmembertextfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 150, 70, 30));

        borrowingrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        borrowingrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        borrowingrefreshbutton.setText("Refresh");
        add(borrowingrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));

        borrowingprintbutton.setBackground(new java.awt.Color(71, 85, 105));
        borrowingprintbutton.setForeground(new java.awt.Color(255, 255, 255));
        borrowingprintbutton.setText("Print");
        add(borrowingprintbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 110, 70, 30));

        borrowingexportbutton.setBackground(new java.awt.Color(71, 85, 105));
        borrowingexportbutton.setForeground(new java.awt.Color(255, 255, 255));
        borrowingexportbutton.setText("Export CSV");
        add(borrowingexportbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 110, -1, 30));

        borrowingreturnbutton.setBackground(new java.awt.Color(71, 85, 105));
        borrowingreturnbutton.setForeground(new java.awt.Color(255, 255, 255));
        borrowingreturnbutton.setText("Return");
        add(borrowingreturnbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 110, 80, 30));

        borrowingissuebutton.setBackground(new java.awt.Color(71, 85, 105));
        borrowingissuebutton.setForeground(new java.awt.Color(255, 255, 255));
        borrowingissuebutton.setText("+Issue");
        add(borrowingissuebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 110, -1, 30));

        borrowingclearbutton.setBackground(new java.awt.Color(71, 85, 105));
        borrowingclearbutton.setForeground(new java.awt.Color(255, 255, 255));
        borrowingclearbutton.setText("Clear");
        add(borrowingclearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 150, 90, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel borrowingandreturnslabel;
    private javax.swing.JPanel borrowingbottompanel;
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
    private javax.swing.JTable borrowingtable;
    private javax.swing.JLabel borrowingtolabel;
    private javax.swing.JPanel borrowingtoppanel;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
