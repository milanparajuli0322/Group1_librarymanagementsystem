package view;

import javax.swing.JButton;
import javax.swing.JTable;

public class ReservationsPanel extends javax.swing.JPanel
{
    public ReservationsPanel()
    {
        initComponents();
    }

    public JButton getReserveButton()
    {
        return reservationreservebutton;
    }

    public JButton getCancelButton()
    {
        return reservationcancelbutton;
    }

    public JButton getRefreshButton()
    {
        return reservationrefreshbutton;
    }

    public JTable getReservationTable()
    {
        return reservationstable;
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        reservationcancelbutton = new javax.swing.JButton();
        reservationrefreshbutton = new javax.swing.JButton();
        reservationreservebutton = new javax.swing.JButton();
        reservationlistLabel = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        reservationstable = new javax.swing.JTable();
        reservationsbottompanel = new javax.swing.JPanel();
        reservationstoppanel = new javax.swing.JPanel();
        reservationslabel = new javax.swing.JLabel();
        reservationsdescriptionlabel = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reservationcancelbutton.setBackground(new java.awt.Color(71, 85, 105));
        reservationcancelbutton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        reservationcancelbutton.setForeground(new java.awt.Color(255, 255, 255));
        reservationcancelbutton.setText("Cancel");
        reservationcancelbutton.setFocusPainted(false);
        add(reservationcancelbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 110, -1, 30));

        reservationrefreshbutton.setBackground(new java.awt.Color(71, 85, 105));
        reservationrefreshbutton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        reservationrefreshbutton.setForeground(new java.awt.Color(255, 255, 255));
        reservationrefreshbutton.setText("Refresh");
        reservationrefreshbutton.setFocusPainted(false);
        add(reservationrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 110, -1, 30));

        reservationreservebutton.setBackground(new java.awt.Color(71, 85, 105));
        reservationreservebutton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        reservationreservebutton.setForeground(new java.awt.Color(255, 255, 255));
        reservationreservebutton.setText("+Reserve");
        reservationreservebutton.setFocusPainted(false);
        add(reservationreservebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 110, 110, 30));

        reservationlistLabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        reservationlistLabel.setForeground(new java.awt.Color(255, 255, 255));
        reservationlistLabel.setText("Reservation List");
        add(reservationlistLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 150, 30));

        reservationstable.setAutoCreateRowSorter(true);
        reservationstable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Member", "Book", "Reserved on ", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        reservationstable.setOpaque(false);
        reservationstable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        reservationstable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(reservationstable);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 180, 720, 480));

        reservationsbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reservationsbottompanel.setOpaque(false);
        reservationsbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        add(reservationsbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, 760, 520));

        reservationstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        reservationstoppanel.setOpaque(false);
        reservationstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reservationslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        reservationslabel.setForeground(new java.awt.Color(255, 255, 255));
        reservationslabel.setText("Reservations");
        reservationstoppanel.add(reservationslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 225, 34));

        reservationsdescriptionlabel.setFont(new java.awt.Font("Liberation Sans", 0, 14)); // NOI18N
        reservationsdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        reservationsdescriptionlabel.setText("Books reserved by members.");
        reservationstoppanel.add(reservationsdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        add(reservationstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton reservationcancelbutton;
    private javax.swing.JLabel reservationlistLabel;
    private javax.swing.JButton reservationrefreshbutton;
    private javax.swing.JButton reservationreservebutton;
    private javax.swing.JPanel reservationsbottompanel;
    private javax.swing.JLabel reservationsdescriptionlabel;
    private javax.swing.JLabel reservationslabel;
    private javax.swing.JTable reservationstable;
    private javax.swing.JPanel reservationstoppanel;
    // End of variables declaration//GEN-END:variables
}
