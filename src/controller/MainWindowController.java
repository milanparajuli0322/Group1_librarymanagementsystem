package controller;

import view.MainWindow;
import view.AccountsPanel;
import view.MembershipPanel;
import view.MembersPanel;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Font;

public class MainWindowController
{
    private final MainWindow view;
    private final UserController userController;
    private final AccountController accountController;
    private final MembershipController membershipController;
    private final MembersController membersController;

    public MainWindowController(MainWindow view)
    {
        this.view = view;
        userController = new UserController();

        initializePages();

        AccountsPanel accountsOptions = new AccountsPanel();
        view.getContentPanel().add(accountsOptions, "ACCOUNTS");

        accountController = new AccountController(view, accountsOptions);

        MembershipPanel membershipPanel = new MembershipPanel();
        view.getContentPanel().add(membershipPanel, "MEMBERSHIP");

        membershipController = new MembershipController(membershipPanel);

        MembersPanel membersPanel = new MembersPanel();
        view.getContentPanel().add(membersPanel, "MEMBERS");

        membersController = new MembersController(membersPanel);

        initializeListeners();
    }

    private void initializePages()
    {
        view.setContentLayout();

        JPanel contentPanel = view.getContentPanel();

        contentPanel.add(new view.DashboardPanel(), "DASHBOARD");
        contentPanel.add(new view.BooksPanel(), "BOOKS");
        contentPanel.add(createPlaceholder("Borrowing"), "BORROWING");
        contentPanel.add(createPlaceholder("Overdue"), "OVERDUE");
        contentPanel.add(createPlaceholder("Reservations"), "RESERVATIONS");
        contentPanel.add(createPlaceholder("Fines"), "FINES");
        contentPanel.add(new view.ReportsPanel(), "REPORTS");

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
        view.addAccountsListener(e -> view.showPage("ACCOUNTS"));
    }
}
