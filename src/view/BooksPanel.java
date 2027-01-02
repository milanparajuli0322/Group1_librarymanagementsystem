package view;

import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import javax.swing.JTable;

public class BooksPanel extends javax.swing.JPanel
{
    public BooksPanel()
    {
        initComponents();
    }

    public JTable getBooksTable()
    {
        return bookstable;
    }

    public String getSearchText()
    {
        return bookssearchfield.getText().trim();
    }

    public String getSelectedFilter()
    {
        Object v = booksfiltercombobox.getSelectedItem();
        return v == null ? "Filter" : v.toString().trim();
    }

    public String getSelectedSort()
    {
        Object v = bookssortcombobox.getSelectedItem();
        return v == null ? "Sort" : v.toString().trim();
    }

    public void clearSearchField()
    {
        bookssearchfield.setText("");
    }

    public void resetFilters()
    {
        booksfiltercombobox.setSelectedIndex(0);
        bookssortcombobox.setSelectedIndex(0);
    }

    public void addSearchFieldClickListener(MouseListener listener)
    {
        bookssearchfield.addMouseListener(listener);
    }

    public void addSearchListener(ActionListener listener)
    {
        bookssearchbutton.addActionListener(listener);
        bookssearchfield.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener)
    {
        booksclearbutton.addActionListener(listener);
    }

    public void addAddBookListener(ActionListener listener)
    {
        booksaddbutton.addActionListener(listener);
    }

    public void addEditBookListener(ActionListener listener)
    {
        bookseditbutton.addActionListener(listener);
    }

    public void addDeleteBookListener(ActionListener listener)
    {
        booksdeletebutton.addActionListener(listener);
    }

    public void addRefreshListener(ActionListener listener)
    {
        booksrefreshbutton.addActionListener(listener);
    }

    public void addReportLostListener(ActionListener listener)
    {
        booksreportlostbutton.addActionListener(listener);
    }

    public void addFilterChangeListener(ActionListener listener)
    {
        booksfiltercombobox.addActionListener(listener);
    }

    public void addSortChangeListener(ActionListener listener)
    {
        bookssortcombobox.addActionListener(listener);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bookstoppanel = new javax.swing.JPanel();
        bookslabel = new javax.swing.JLabel();
        booksdescriptionlabel = new javax.swing.JLabel();
        booksreportlostbutton = new javax.swing.JButton();
        booksdeletebutton = new javax.swing.JButton();
        bookseditbutton = new javax.swing.JButton();
        booksaddbutton = new javax.swing.JButton();
        bookssearchbutton = new javax.swing.JButton();
        bookcataloguelabel = new javax.swing.JLabel();
        booksbottompanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        bookstable = new javax.swing.JTable();
        booksclearbutton = new javax.swing.JButton();
        booksrefreshbutton = new javax.swing.JButton();
        bookssearchfield = new javax.swing.JTextField();
        booksfiltercombobox = new javax.swing.JComboBox<>();
        bookssortcombobox = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bookstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        bookstoppanel.setOpaque(false);
        bookstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bookslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        bookslabel.setForeground(new java.awt.Color(255, 255, 255));
        bookslabel.setText("Books");
        bookstoppanel.add(bookslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        booksdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        booksdescriptionlabel.setText("Manage the book catalogue.");
        bookstoppanel.add(booksdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 200, -1));

        add(bookstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        booksreportlostbutton.setBackground(new java.awt.Color(71, 85, 105));
        booksreportlostbutton.setForeground(new java.awt.Color(255, 255, 255));
        booksreportlostbutton.setText("Report Lost/Damaged");
        booksreportlostbutton.setFocusPainted(false);
        add(booksreportlostbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 110, 180, 30));

        booksdeletebutton.setBackground(new java.awt.Color(71, 85, 105));
        booksdeletebutton.setForeground(new java.awt.Color(255, 255, 255));
        booksdeletebutton.setText("Delete");
        booksdeletebutton.setFocusPainted(false);
        add(booksdeletebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 110, 90, 30));

        bookseditbutton.setBackground(new java.awt.Color(71, 85, 105));
        bookseditbutton.setForeground(new java.awt.Color(255, 255, 255));
        bookseditbutton.setText("Edit");
        bookseditbutton.setFocusPainted(false);
        add(bookseditbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 110, 90, 30));

        booksaddbutton.setBackground(new java.awt.Color(71, 85, 105));
        booksaddbutton.setForeground(new java.awt.Color(255, 255, 255));
        booksaddbutton.setText("+Add");
        booksaddbutton.setFocusPainted(false);
        add(booksaddbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 110, 90, 30));

        bookssearchbutton.setBackground(new java.awt.Color(71, 85, 105));
        bookssearchbutton.setForeground(new java.awt.Color(255, 255, 255));
        bookssearchbutton.setText("Search");
        bookssearchbutton.setFocusPainted(false);
        add(bookssearchbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 150, 90, 30));

        bookcataloguelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        bookcataloguelabel.setForeground(new java.awt.Color(255, 255, 255));
        bookcataloguelabel.setText("Book Catalogue");
        add(bookcataloguelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 140, 30));

        booksbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        booksbottompanel.setOpaque(false);
        booksbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jScrollPane1.setOpaque(false);

        bookstable.setForeground(new java.awt.Color(255, 255, 255));
        bookstable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Title", "Author", "ISBN", "Category", "Location", "Qty", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        bookstable.setOpaque(false);
        bookstable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(bookstable);

        booksbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 440));

        add(booksbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 760, 480));

        booksclearbutton.setBackground(new java.awt.Color(71, 85, 105));
        booksclearbutton.setForeground(new java.awt.Color(255, 255, 255));
        booksclearbutton.setText("Clear");
        booksclearbutton.setFocusPainted(false);
        add(booksclearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 150, 90, 30));

        booksrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        booksrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        booksrefreshbutton.setText("Refresh");
        booksrefreshbutton.setFocusPainted(false);
        add(booksrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));

        bookssearchfield.setBackground(new java.awt.Color(71, 85, 105));
        bookssearchfield.setForeground(new java.awt.Color(255, 255, 255));
        bookssearchfield.setCaretColor(new java.awt.Color(255, 255, 255));
        add(bookssearchfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 150, 320, 30));

        booksfiltercombobox.setBackground(new java.awt.Color(71, 85, 105));
        booksfiltercombobox.setForeground(new java.awt.Color(255, 255, 255));
        booksfiltercombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Filter", "Category", "Author", "Shelf", "Rack", "Section" }));
        add(booksfiltercombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 100, 30));

        bookssortcombobox.setBackground(new java.awt.Color(71, 85, 105));
        bookssortcombobox.setForeground(new java.awt.Color(255, 255, 255));
        bookssortcombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sort", "Title A-Z", "Title Z-A", "Date Newest", "Date Oldest" }));
        add(bookssortcombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 150, -1, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bookcataloguelabel;
    private javax.swing.JButton booksaddbutton;
    private javax.swing.JPanel booksbottompanel;
    private javax.swing.JButton booksclearbutton;
    private javax.swing.JButton booksdeletebutton;
    private javax.swing.JLabel booksdescriptionlabel;
    private javax.swing.JButton bookseditbutton;
    private javax.swing.JComboBox<String> booksfiltercombobox;
    private javax.swing.JLabel bookslabel;
    private javax.swing.JButton booksrefreshbutton;
    private javax.swing.JButton booksreportlostbutton;
    private javax.swing.JButton bookssearchbutton;
    private javax.swing.JTextField bookssearchfield;
    private javax.swing.JComboBox<String> bookssortcombobox;
    private javax.swing.JTable bookstable;
    private javax.swing.JPanel bookstoppanel;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
