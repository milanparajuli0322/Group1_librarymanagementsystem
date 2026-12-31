package view;

import java.awt.event.ActionListener;

public class SettingsPanel extends javax.swing.JPanel
{
    public SettingsPanel()
    {
        initComponents();
    }

    public int getTimeoutMinutes()
    {
        return Integer.parseInt(sessiontimeoutcombobox.getSelectedItem().toString());
    }

    public void setTimeoutMinutes(int minutes)
    {
        sessiontimeoutcombobox.setSelectedItem(String.valueOf(minutes));
    }

    public void addSaveListener(ActionListener listener)
    {
        settingssavesettingbutton.addActionListener(listener);
    }

    public int getOverdueFine()
    {
        return Integer.parseInt(
                settingoverduefinecombobox.getSelectedItem().toString());
    }

    public int getLostBookFine()
    {
        return Integer.parseInt(
                settingsbooklostfinecombobox.getSelectedItem().toString());
    }

    public int getDamagedBookFine()
    {
        return Integer.parseInt(
                settingsbookdamagedfinecombobox.getSelectedItem().toString());
    }

    public void setOverdueFine(int amount)
    {
        settingoverduefinecombobox.setSelectedItem(String.valueOf(amount));
    }

    public void setLostBookFine(int amount)
    {
        settingsbooklostfinecombobox.setSelectedItem(String.valueOf(amount));
    }

    public void setDamagedBookFine(int amount)
    {
        settingsbookdamagedfinecombobox.setSelectedItem(String.valueOf(amount));
    }

    public void addFineSaveListener(ActionListener listener)
    {
        settingsfinescontainsavebutton.addActionListener(listener);
    }

    public void addComboBoxSelectionListener(ActionListener listener)
    {
        sessiontimeoutcombobox.addActionListener(listener);
        settingoverduefinecombobox.addActionListener(listener);
        settingsbooklostfinecombobox.addActionListener(listener);
        settingsbookdamagedfinecombobox.addActionListener(listener);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        settingstoppanel = new javax.swing.JPanel();
        settingslabel = new javax.swing.JLabel();
        settingsdescriptionlabel = new javax.swing.JLabel();
        settingsbottompanel = new javax.swing.JPanel();
        sessiontimeoutlabel = new javax.swing.JLabel();
        sessiontimeoutwarninglabel = new javax.swing.JLabel();
        sessiontimeoutcombobox = new javax.swing.JComboBox<>();
        settingssavesettingbutton = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        settingsbooklostfinelabel = new javax.swing.JLabel();
        settingsbookdamagedfinelabel = new javax.swing.JLabel();
        settingsoverduefinelabel = new javax.swing.JLabel();
        settingoverduefinecombobox = new javax.swing.JComboBox<>();
        settingsbooklostfinecombobox = new javax.swing.JComboBox<>();
        settingsbookdamagedfinecombobox = new javax.swing.JComboBox<>();
        settingsfinescontainsavebutton = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        settingstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        settingstoppanel.setOpaque(false);
        settingstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        settingslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        settingslabel.setForeground(new java.awt.Color(255, 255, 255));
        settingslabel.setText("Settings");
        settingstoppanel.add(settingslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        settingsdescriptionlabel.setForeground(new java.awt.Color(255, 255, 255));
        settingsdescriptionlabel.setText("Configure settings for session timeout.");
        settingstoppanel.add(settingsdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        add(settingstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        settingsbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        settingsbottompanel.setOpaque(false);
        settingsbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        sessiontimeoutlabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        sessiontimeoutlabel.setForeground(new java.awt.Color(255, 255, 255));
        sessiontimeoutlabel.setText("Session Timeout (minutes) :");
        settingsbottompanel.add(sessiontimeoutlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, -1, -1));

        sessiontimeoutwarninglabel.setForeground(new java.awt.Color(255, 255, 255));
        sessiontimeoutwarninglabel.setText("Users will receive a warning 1 minute before automatic logout.");
        settingsbottompanel.add(sessiontimeoutwarninglabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, -1, -1));

        sessiontimeoutcombobox.setBackground(new java.awt.Color(71, 85, 105));
        sessiontimeoutcombobox.setForeground(new java.awt.Color(255, 255, 255));
        sessiontimeoutcombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "30", "25", "20", "15", "10", "5", "2" }));
        sessiontimeoutcombobox.setSelectedIndex(5);
        sessiontimeoutcombobox.setToolTipText("");
        settingsbottompanel.add(sessiontimeoutcombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 50, 150, 30));

        settingssavesettingbutton.setBackground(new java.awt.Color(71, 85, 105));
        settingssavesettingbutton.setForeground(new java.awt.Color(255, 255, 255));
        settingssavesettingbutton.setText("Save Settings");
        settingssavesettingbutton.setFocusPainted(false);
        settingsbottompanel.add(settingssavesettingbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 100, 150, 30));

        add(settingsbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 390, 450, 230));

        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        settingsbooklostfinelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        settingsbooklostfinelabel.setForeground(new java.awt.Color(255, 255, 255));
        settingsbooklostfinelabel.setText("Book Lost Fine :");
        jPanel1.add(settingsbooklostfinelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, -1, -1));

        settingsbookdamagedfinelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        settingsbookdamagedfinelabel.setForeground(new java.awt.Color(255, 255, 255));
        settingsbookdamagedfinelabel.setText("Book Damaged Fine :");
        jPanel1.add(settingsbookdamagedfinelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, -1, -1));

        settingsoverduefinelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        settingsoverduefinelabel.setForeground(new java.awt.Color(255, 255, 255));
        settingsoverduefinelabel.setText("Overdue Per Day Fine :");
        jPanel1.add(settingsoverduefinelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, -1, -1));

        settingoverduefinecombobox.setBackground(new java.awt.Color(71, 85, 105));
        settingoverduefinecombobox.setForeground(new java.awt.Color(255, 255, 255));
        settingoverduefinecombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "50", "100", "150", "200" }));
        settingoverduefinecombobox.setSelectedIndex(1);
        jPanel1.add(settingoverduefinecombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 40, 150, 30));

        settingsbooklostfinecombobox.setBackground(new java.awt.Color(71, 85, 105));
        settingsbooklostfinecombobox.setForeground(new java.awt.Color(255, 255, 255));
        settingsbooklostfinecombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "500", "1000", "1500", "2000", "2500" }));
        settingsbooklostfinecombobox.setSelectedIndex(1);
        jPanel1.add(settingsbooklostfinecombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 80, 150, 30));

        settingsbookdamagedfinecombobox.setBackground(new java.awt.Color(71, 85, 105));
        settingsbookdamagedfinecombobox.setForeground(new java.awt.Color(255, 255, 255));
        settingsbookdamagedfinecombobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "500", "1000", "1500", "2000", "2500" }));
        jPanel1.add(settingsbookdamagedfinecombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 120, 150, 30));

        settingsfinescontainsavebutton.setBackground(new java.awt.Color(71, 85, 105));
        settingsfinescontainsavebutton.setForeground(new java.awt.Color(255, 255, 255));
        settingsfinescontainsavebutton.setText("Save Settings");
        settingsfinescontainsavebutton.setFocusPainted(false);
        jPanel1.add(settingsfinescontainsavebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 170, 150, 30));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 140, 450, 230));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel jPanel1;
    private javax.swing.JComboBox<String> sessiontimeoutcombobox;
    private javax.swing.JLabel sessiontimeoutlabel;
    private javax.swing.JLabel sessiontimeoutwarninglabel;
    private javax.swing.JComboBox<String> settingoverduefinecombobox;
    private javax.swing.JComboBox<String> settingsbookdamagedfinecombobox;
    private javax.swing.JLabel settingsbookdamagedfinelabel;
    private javax.swing.JComboBox<String> settingsbooklostfinecombobox;
    private javax.swing.JLabel settingsbooklostfinelabel;
    private javax.swing.JPanel settingsbottompanel;
    private javax.swing.JLabel settingsdescriptionlabel;
    private javax.swing.JButton settingsfinescontainsavebutton;
    private javax.swing.JLabel settingslabel;
    private javax.swing.JLabel settingsoverduefinelabel;
    private javax.swing.JButton settingssavesettingbutton;
    private javax.swing.JPanel settingstoppanel;
    // End of variables declaration//GEN-END:variables
}
