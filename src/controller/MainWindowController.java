package controller;

import view.MainWindow;
import view.AccountsPanel;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.JOptionPane;
import javax.swing.JDialog;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainWindowController
{
    private final MainWindow view;
    private final UserController userController;

    private boolean isAccountsOpen = false;

    public MainWindowController(MainWindow view)
    {
        this.view = view;
        userController = new UserController();

        initializePages();
        initializeListeners();

        view.setAccountsButtonVisible(
                userController.isAdministrator()
        );
    }

    private void initializePages()
    {
        view.setContentLayout();

        JPanel contentPanel = view.getContentPanel();

        contentPanel.add(new view.DashboardPanel(), "DASHBOARD");
        contentPanel.add(new view.BooksPanel(), "BOOKS");
        contentPanel.add(new view.MembersPanel(), "MEMBERS");
        contentPanel.add(new view.MembershipPanel(), "MEMBERSHIP");
        contentPanel.add(createPlaceholder("Borrowing"), "BORROWING");
        contentPanel.add(createPlaceholder("Overdue"), "OVERDUE");
        contentPanel.add(createPlaceholder("Reservations"), "RESERVATIONS");
        contentPanel.add(createPlaceholder("Fines"), "FINES");
        contentPanel.add(new view.ReportsPanel(), "REPORTS");
        contentPanel.add(createPlaceholder("Accounts"), "ACCOUNTS");

        view.showPage("DASHBOARD");
    }

    private JPanel createPlaceholder(String title)
    {
        JPanel panel = new JPanel();

        JLabel label = new JLabel(
                title + " Page",
                SwingConstants.CENTER
        );

        label.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(label);

        return panel;
    }

    private void initializeListeners()
    {
        view.addDashboardListener(e -> view.showPage("DASHBOARD"));
        view.addBooksListener(e -> view.showPage("BOOKS"));
        view.addMembersListener(e -> view.showPage("MEMBERS"));
        view.addMembershipListener(e -> view.showPage("MEMBERSHIP"));
        view.addBorrowingListener(e -> view.showPage("BORROWING"));
        view.addOverdueListener(e -> view.showPage("OVERDUE"));
        view.addReservationsListener(e -> view.showPage("RESERVATIONS"));
        view.addFinesListener(e -> view.showPage("FINES"));
        view.addReportsListener(e -> view.showPage("REPORTS"));
        view.addAccountsListener(e -> showAccountsMenu());
    }

    private void showAccountsMenu()
    {
        if (!userController.isAdministrator())
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Access denied. Only administrators can manage accounts.",
                    "Permission Denied",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (isAccountsOpen)
        {
            return;
        }

        isAccountsOpen = true;

        JDialog dialog = new JDialog(
                view,
                "Manage Accounts",
                true
        );

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        dialog.setContentPane(new AccountsPanel());

        dialog.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosed(WindowEvent e)
            {
                isAccountsOpen = false;
            }
        });

        dialog.setSize(950, 600);
        dialog.setLocationRelativeTo(view);
        dialog.setVisible(true);
    }
}
