package view;

public class BooksPanel extends javax.swing.JPanel 
{
    public BooksPanel() 
    {
        initComponents();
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

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bookstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        bookstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bookslabel.setFont(new java.awt.Font("Liberation Sans", 1, 24)); // NOI18N
        bookslabel.setText("Books");
        bookstoppanel.add(bookslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        booksdescriptionlabel.setText("Manage the book Catalogue.");
        bookstoppanel.add(booksdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 200, -1));

        add(bookstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 70));

        booksreportlostbutton.setText("Report Lost/Damaged");
        booksreportlostbutton.setFocusPainted(false);
        add(booksreportlostbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 110, 180, 30));

        booksdeletebutton.setText("Delete");
        booksdeletebutton.setFocusPainted(false);
        add(booksdeletebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 110, 90, 30));

        bookseditbutton.setText("Edit");
        bookseditbutton.setFocusPainted(false);
        add(bookseditbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 110, 90, 30));

        booksaddbutton.setText("+Add");
        booksaddbutton.setFocusPainted(false);
        add(booksaddbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 110, 90, 30));

        bookssearchbutton.setText("Search");
        bookssearchbutton.setFocusPainted(false);
        add(bookssearchbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 150, 90, 30));

        bookcataloguelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        bookcataloguelabel.setText("Book Catalogue");
        add(bookcataloguelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 140, 30));

        booksbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        booksbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bookstable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Title", "Author", "ISBN", "Category", "Qty", "Status"
            }
        ));
        jScrollPane1.setViewportView(bookstable);

        booksbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 440));

        add(booksbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 760, 480));

        booksclearbutton.setText("Clear");
        booksclearbutton.setFocusPainted(false);
        add(booksclearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 150, 90, 30));

        booksrefreshbutton.setText("Refresh");
        booksrefreshbutton.setFocusPainted(false);
        add(booksrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));
        add(bookssearchfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 560, 30));
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bookcataloguelabel;
    private javax.swing.JButton booksaddbutton;
    private javax.swing.JPanel booksbottompanel;
    private javax.swing.JButton booksclearbutton;
    private javax.swing.JButton booksdeletebutton;
    private javax.swing.JLabel booksdescriptionlabel;
    private javax.swing.JButton bookseditbutton;
    private javax.swing.JLabel bookslabel;
    private javax.swing.JButton booksrefreshbutton;
    private javax.swing.JButton booksreportlostbutton;
    private javax.swing.JButton bookssearchbutton;
    private javax.swing.JTextField bookssearchfield;
    private javax.swing.JTable bookstable;
    private javax.swing.JPanel bookstoppanel;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
