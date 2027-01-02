package view;

import java.awt.event.ActionListener;

public class CategoryPanel extends javax.swing.JPanel
{
    public CategoryPanel()
    {
        initComponents();
    }

    public javax.swing.JTable getCategoriesTable()
    {
        return categoriestable;
    }

    public void addAddListener(ActionListener listener)
    {
        categoriesaddbutton.addActionListener(listener);
    }

    public void addEditListener(ActionListener listener)
    {
        categorieseditbutton.addActionListener(listener);
    }

    public void addDeleteListener(ActionListener listener)
    {
        categoriesdeletebutton.addActionListener(listener);
    }

    public void addRefreshListener(ActionListener listener)
    {
        categoriesrefreshbutton.addActionListener(listener);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        categoriesbottompanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        categoriestable = new javax.swing.JTable();
        categoriestoppanel = new javax.swing.JPanel();
        categorieslabel = new javax.swing.JLabel();
        categoriesdescriptionlabel = new javax.swing.JLabel();
        categorylistlabel = new javax.swing.JLabel();
        categoriesdeletebutton = new javax.swing.JButton();
        categorieseditbutton = new javax.swing.JButton();
        categoriesrefreshbutton = new javax.swing.JButton();
        categoriesaddbutton = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        categoriesbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        categoriesbottompanel.setOpaque(false);
        categoriesbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        categoriestable.setForeground(new java.awt.Color(255, 255, 255));
        categoriestable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Category", "Description"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        categoriestable.setOpaque(false);
        categoriestable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(categoriestable);

        categoriesbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 480));

        add(categoriesbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, 760, 520));

        categoriestoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        categoriestoppanel.setOpaque(false);
        categoriestoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        categorieslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        categorieslabel.setForeground(new java.awt.Color(255, 255, 255));
        categorieslabel.setText("Categories");
        categoriestoppanel.add(categorieslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        categoriesdescriptionlabel.setBackground(new java.awt.Color(255, 255, 255));
        categoriesdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        categoriesdescriptionlabel.setText("Configure book categories.");
        categoriestoppanel.add(categoriesdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        add(categoriestoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        categorylistlabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        categorylistlabel.setForeground(new java.awt.Color(255, 255, 255));
        categorylistlabel.setText("Category List");
        add(categorylistlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, 30));

        categoriesdeletebutton.setBackground(new java.awt.Color(71, 85, 105));
        categoriesdeletebutton.setForeground(new java.awt.Color(255, 255, 255));
        categoriesdeletebutton.setText("Delete");
        categoriesdeletebutton.setFocusPainted(false);
        add(categoriesdeletebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 110, 90, 30));

        categorieseditbutton.setBackground(new java.awt.Color(71, 85, 105));
        categorieseditbutton.setForeground(new java.awt.Color(255, 255, 255));
        categorieseditbutton.setText("Edit");
        categorieseditbutton.setFocusPainted(false);
        add(categorieseditbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 110, 90, 30));

        categoriesrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        categoriesrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        categoriesrefreshbutton.setText("Refresh");
        categoriesrefreshbutton.setFocusPainted(false);
        add(categoriesrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));

        categoriesaddbutton.setBackground(new java.awt.Color(71, 85, 105));
        categoriesaddbutton.setForeground(new java.awt.Color(255, 255, 255));
        categoriesaddbutton.setText("+Add");
        categoriesaddbutton.setFocusPainted(false);
        add(categoriesaddbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 110, 90, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton categoriesaddbutton;
    private javax.swing.JPanel categoriesbottompanel;
    private javax.swing.JButton categoriesdeletebutton;
    private javax.swing.JLabel categoriesdescriptionlabel;
    private javax.swing.JButton categorieseditbutton;
    private javax.swing.JLabel categorieslabel;
    private javax.swing.JButton categoriesrefreshbutton;
    private javax.swing.JTable categoriestable;
    private javax.swing.JPanel categoriestoppanel;
    private javax.swing.JLabel categorylistlabel;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
