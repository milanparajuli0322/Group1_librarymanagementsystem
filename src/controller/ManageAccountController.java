package controller;

import model.User;
import view.MainWindow;
import view.ManageAccountsPanel;
import view.BackgroundPanel;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ManageAccountController
{
    private final MainWindow parent;
    private final UserController userController;

    private JDialog manageAccountsDialog;
    private ManageAccountsPanel manageAccountsPanel;

    public ManageAccountController(
            MainWindow parent,
            UserController userController)
    {
        this.parent = parent;
        this.userController = userController;
    }

    private boolean requireAdmin()
    {
        if (!userController.isAdministrator())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    parent,
                    "Access denied. Administrator access required.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        return true;
    }

    public void openManageAccounts()
    {
        if (!requireAdmin())
        {
            return;
        }

        if (manageAccountsDialog != null
                && manageAccountsDialog.isShowing())
        {
            manageAccountsDialog.toFront();
            return;
        }

        manageAccountsPanel = new ManageAccountsPanel();

        manageAccountsPanel.addAddListener(e -> addAccount());
        manageAccountsPanel.addEditListener(e -> editAccount());
        manageAccountsPanel.addDeleteListener(e -> deleteAccount());
        manageAccountsPanel.addRefreshListener(e ->
        {
            SoundManager.playClick();
            loadAccounts();
        });

        styleTableForTranslucency();
        loadAccounts();

        manageAccountsPanel.getAccountsTable().addMouseListener(
                new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                {
                    JTable table = manageAccountsPanel.getAccountsTable();
                    int row = table.rowAtPoint(e.getPoint());

                    if (row >= 0)
                    {
                        table.setRowSelectionInterval(row, row);
                        showAccountDetails(row);
                    }
                }
            }
        });

        manageAccountsDialog = new JDialog(
                parent,
                "Manage Accounts",
                true
        );

        manageAccountsDialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        BackgroundPanel dialogBackground =
                new BackgroundPanel("/images/MainWallpaper.png");

        dialogBackground.setLayout(new BorderLayout());

        manageAccountsPanel.setOpaque(false);

        dialogBackground.add(
                manageAccountsPanel,
                BorderLayout.CENTER
        );

        manageAccountsDialog.setContentPane(dialogBackground);

        manageAccountsDialog.setSize(820, 740);
        manageAccountsDialog.setLocationRelativeTo(parent);

        manageAccountsDialog.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosed(WindowEvent e)
            {
                manageAccountsDialog = null;
                manageAccountsPanel = null;
            }
        });

        manageAccountsDialog.setVisible(true);
    }

    private void styleTableForTranslucency()
    {
        JTable table = manageAccountsPanel.getAccountsTable();

        table.setBackground(new Color(0, 0, 0, 0));
        table.setSelectionBackground(new Color(71, 85, 105));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(148, 163, 184, 100));
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer()
        {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column)
            {
                super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

                setOpaque(isSelected);

                if (isSelected)
                {
                    setBackground(new Color(71, 85, 105));
                    setForeground(Color.WHITE);
                }
                else
                {
                    setBackground(new Color(0, 0, 0, 0));
                    setForeground(Color.WHITE);
                }

                return this;
            }
        };

        table.setDefaultRenderer(Object.class, renderer);

        JTableHeader header = table.getTableHeader();

        header.setOpaque(true);
        header.setBackground(new Color(30, 41, 59));
        header.setForeground(Color.WHITE);

        header.setDefaultRenderer(new DefaultTableCellRenderer()
        {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column)
            {
                super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

                setOpaque(true);
                setBackground(new Color(30, 41, 59));
                setForeground(Color.WHITE);
                setHorizontalAlignment(CENTER);

                return this;
            }
        });

        if (table.getParent() instanceof JViewport)
        {
            JViewport viewport = (JViewport) table.getParent();

            viewport.setOpaque(false);

            if (viewport.getParent() instanceof JScrollPane)
            {
                JScrollPane scrollPane =
                        (JScrollPane) viewport.getParent();

                scrollPane.setOpaque(false);
                scrollPane.getViewport().setOpaque(false);
                scrollPane.setBackground(new Color(0, 0, 0, 0));
                scrollPane.setBorder(null);
            }
        }
    }

    private void showAccountDetails(int selectedRow)
    {
        JTable table = manageAccountsPanel.getAccountsTable();

        int modelRow = table.convertRowIndexToModel(selectedRow);

        String id = table.getModel().getValueAt(modelRow, 0).toString();
        String username = table.getModel().getValueAt(modelRow, 1).toString();
        String email = table.getModel().getValueAt(modelRow, 2).toString();
        String role = table.getModel().getValueAt(modelRow, 3).toString();
        String status = table.getModel().getValueAt(modelRow, 4).toString();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        addDetail(panel, "User ID:", id);
        addDetail(panel, "Username:", username);
        addDetail(panel, "Email:", email);
        addDetail(panel, "Role:", role);
        addDetail(panel, "Status:", status);

        JOptionPane.showMessageDialog(
                manageAccountsPanel,
                panel,
                "Account Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addDetail(JPanel panel, String label, String value)
    {
        panel.add(new JLabel(label));

        panel.add(new JLabel(
                value == null || value.trim().isEmpty()
                        ? "Not assigned"
                        : value
        ));
    }

    private void loadAccounts()
    {
        if (manageAccountsPanel == null)
        {
            return;
        }

        DefaultTableModel tableModel =
                (DefaultTableModel) manageAccountsPanel
                        .getAccountsTable()
                        .getModel();

        tableModel.setRowCount(0);

        for (User user : userController.getAllUsers())
        {
            tableModel.addRow(new Object[]
            {
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
            });
        }
    }

    private User getSelectedUser()
    {
        JTable table = manageAccountsPanel.getAccountsTable();

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            return null;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        return new User(
                Integer.parseInt(
                        table.getModel().getValueAt(modelRow, 0).toString()
                ),
                table.getModel().getValueAt(modelRow, 1).toString(),
                table.getModel().getValueAt(modelRow, 2).toString(),
                "",
                table.getModel().getValueAt(modelRow, 3).toString(),
                table.getModel().getValueAt(modelRow, 4).toString()
        );
    }

    private void addAccount()
    {
        if (!requireAdmin())
        {
            return;
        }

        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JComboBox<String> roleBox = new JComboBox<>(
                new String[]{"LIBRARIAN", "ADMIN"}
        );

        roleBox.addActionListener(e -> SoundManager.playClick());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleBox);

        int result = JOptionPane.showConfirmDialog(
                manageAccountsPanel,
                panel,
                "Add Account",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        if (!userController.isValidUsername(username))
        {
            SoundManager.playError();
            showMessage(
                    "Username must contain 3–20 letters, numbers, or underscores."
            );
            return;
        }

        if (!userController.isValidEmail(email))
        {
            SoundManager.playError();
            showMessage("Please enter a valid email address.");
            return;
        }

        if (!userController.isValidPassword(password))
        {
            SoundManager.playError();
            showMessage(
                    "Password must be at least 8 characters and contain uppercase, lowercase, and a number."
            );
            return;
        }

        User user = new User(
                0,
                username,
                email,
                password,
                role
        );

        if (userController.addUser(user))
        {
            SoundManager.playSuccess();
            showMessage("Account added successfully.");
            loadAccounts();
        }
        else
        {
            SoundManager.playError();
            showMessage(
                    "Could not add account. Username or email may already exist."
            );
        }
    }

    private void editAccount()
    {
        if (!requireAdmin())
        {
            return;
        }

        User selectedUser = getSelectedUser();

        if (selectedUser == null)
        {
            SoundManager.playError();
            showMessage("Please select an account first.");
            return;
        }

        JTextField usernameField =
                new JTextField(selectedUser.getUsername());

        JTextField emailField =
                new JTextField(selectedUser.getEmail());

        JComboBox<String> statusBox = new JComboBox<>(
                new String[]{"ACTIVE", "INACTIVE"}
        );

        statusBox.setSelectedItem(selectedUser.getStatus());
        statusBox.addActionListener(e -> SoundManager.playClick());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Status:"));
        panel.add(statusBox);

        int result = JOptionPane.showConfirmDialog(
                manageAccountsPanel,
                panel,
                "Edit Account",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String status = (String) statusBox.getSelectedItem();

        if (!userController.isValidUsername(username))
        {
            SoundManager.playError();
            showMessage(
                    "Username must contain 3–20 letters, numbers, or underscores."
            );
            return;
        }

        if (!userController.isValidEmail(email))
        {
            SoundManager.playError();
            showMessage("Please enter a valid email address.");
            return;
        }

        selectedUser.setUsername(username);
        selectedUser.setEmail(email);
        selectedUser.setStatus(status);

        if (userController.updateUser(selectedUser))
        {
            SoundManager.playSuccess();
            showMessage("Account updated successfully.");
            loadAccounts();
        }
        else
        {
            SoundManager.playError();
            showMessage(
                    "Could not update account. Username or email may already exist, "
                    + "or this is the only active administrator."
            );
        }
    }

    private void deleteAccount()
    {
        if (!requireAdmin())
        {
            return;
        }

        User selectedUser = getSelectedUser();

        if (selectedUser == null)
        {
            SoundManager.playError();
            showMessage("Please select an account first.");
            return;
        }

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                manageAccountsPanel,
                "Are you sure you want to delete account '"
                        + selectedUser.getUsername() + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        if (userController.deleteUser(selectedUser.getId()))
        {
            SoundManager.playSuccess();
            showMessage("Account deleted successfully.");
            loadAccounts();
        }
        else
        {
            SoundManager.playError();
            showMessage(
                    "Could not delete account. It may be the current account "
                    + "or the only active administrator."
            );
        }
    }

    private void showMessage(String message)
    {
        JOptionPane.showMessageDialog(manageAccountsPanel, message);
    }
}
