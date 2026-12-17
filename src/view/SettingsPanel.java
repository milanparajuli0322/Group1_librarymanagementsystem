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
        settingsbottompanel.add(sessiontimeoutcombobox, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 50, 130, -1));

        settingssavesettingbutton.setBackground(new java.awt.Color(71, 85, 105));
        settingssavesettingbutton.setForeground(new java.awt.Color(255, 255, 255));
        settingssavesettingbutton.setText("Save Settings");
        settingssavesettingbutton.setFocusPainted(false);
        settingsbottompanel.add(settingssavesettingbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 100, 130, 30));

        add(settingsbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 320, 450, 230));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> sessiontimeoutcombobox;
    private javax.swing.JLabel sessiontimeoutlabel;
    private javax.swing.JLabel sessiontimeoutwarninglabel;
    private javax.swing.JPanel settingsbottompanel;
    private javax.swing.JLabel settingsdescriptionlabel;
    private javax.swing.JLabel settingslabel;
    private javax.swing.JButton settingssavesettingbutton;
    private javax.swing.JPanel settingstoppanel;
    // End of variables declaration//GEN-END:variables
}
