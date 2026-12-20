package controller;

import view.MainWindow;
import view.BooksPanel;
import view.AccountsPanel;
import view.CategoryPanel;
import view.MembershipPanel;
import view.MembersPanel;
import view.SettingsPanel;
import view.BorrowingPanel;
import view.OverduePanel;
import view.ReservationsPanel;
import view.ReportsPanel;
import view.DashboardPanel;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

import java.awt.Font;

public class MainWindowController
{
    private final MainWindow view;
    private final UserController userController;
    private final DashboardController dashboardController;
    private final BookController bookController;
    private final AccountController accountController;
    private final CategoryController categoryController;
    private final MembershipController membershipController;
    private final MembersController membersController;
    private final SettingsController settingsController;
    private final BorrowingController borrowingController;
    private final OverdueController overdueController;
    private final ReservationController reservationController;
    private final ReportsController reportsController;

    public MainWindowController(MainWindow view)
    {
        this.view = view;
        userController = new UserController();

        DashboardPanel dashboardPanel = new DashboardPanel();

        initializePages(dashboardPanel);

        dashboardController =
                new DashboardController(dashboardPanel);

        BooksPanel booksPanel = new BooksPanel();
        view.getContentPanel().add(booksPanel, "BOOKS");
        bookController = new BookController(booksPanel);

        CategoryPanel categoryPanel = new CategoryPanel();
        view.getContentPanel().add(categoryPanel, "CATEGORIES");
        categoryController = new CategoryController(categoryPanel);

        AccountsPanel accountsOptions = new AccountsPanel();
        view.getContentPanel().add(accountsOptions, "ACCOUNTS");
        accountController = new AccountController(view, accountsOptions);

        MembershipPanel membershipPanel = new MembershipPanel();
        view.getContentPanel().add(membershipPanel, "MEMBERSHIP");
        membershipController = new MembershipController(membershipPanel);

        MembersPanel membersPanel = new MembersPanel();
        view.getContentPanel().add(membersPanel, "MEMBERS");
        membersController = new MembersController(membersPanel);

        BorrowingPanel borrowingPanel = new BorrowingPanel();
        view.getContentPanel().add(borrowingPanel, "BORROWING");
        borrowingController = new BorrowingController(
                borrowingPanel,
                bookController::refreshBooks
        );

        OverduePanel overduePanel = new OverduePanel();
        view.getContentPanel().add(overduePanel, "OVERDUE");
        overdueController = new OverdueController(overduePanel);

        ReservationsPanel reservationsPanel = new ReservationsPanel();
        view.getContentPanel().add(reservationsPanel, "RESERVATIONS");
        reservationController = new ReservationController(reservationsPanel);

        ReportsPanel reportsPanel = new ReportsPanel();
        view.getContentPanel().add(reportsPanel, "REPORTS");
        reportsController = new ReportsController(
                reportsPanel,
                bookController,
                membersController
        );

        SettingsPanel settingsPanel = new SettingsPanel();
        view.getContentPanel().add(settingsPanel, "SETTINGS");

        SessionTimeoutManager sessionTimeoutManager =
                new SessionTimeoutManager(view);

        view.setStopTimeoutCallback(sessionTimeoutManager::stop);

        settingsController = new SettingsController(
                settingsPanel,
                sessionTimeoutManager
        );

        view.setSettingsButtonVisible(true);

        initializeListeners();

        sessionTimeoutManager.start();
    }

    private void initializePages(DashboardPanel dashboardPanel)
    {
        view.setContentLayout();

        JPanel contentPanel = view.getContentPanel();

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(createPlaceholder("Fines"), "FINES");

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
        view.addDashboardListener(e ->
        {
            view.showPage("DASHBOARD");
            dashboardController.refreshDashboard();
        });

        view.addBooksListener(e -> view.showPage("BOOKS"));
        view.addCategoriesListener(e -> view.showPage("CATEGORIES"));
        view.addMembersListener(e -> view.showPage("MEMBERS"));

        view.addMembershipListener(e ->
        {
            if (userController.isAdministrator())
            {
                view.showPage("MEMBERSHIP");
            }
            else
            {
                showAdminAccessRequired();
            }
        });

        view.addBorrowingListener(e -> view.showPage("BORROWING"));
        view.addOverdueListener(e -> view.showPage("OVERDUE"));
        view.addReservationsListener(e -> view.showPage("RESERVATIONS"));
        view.addFinesListener(e -> view.showPage("FINES"));
        view.addReportsListener(e -> view.showPage("REPORTS"));
        view.addAccountsListener(e -> view.showPage("ACCOUNTS"));

        view.addSettingsListener(e ->
        {
            if (userController.isAdministrator())
            {
                view.showPage("SETTINGS");
            }
            else
            {
                showAdminAccessRequired();
            }
        });
    }

    private void showAdminAccessRequired()
    {
        JOptionPane.showMessageDialog(
                view,
                "Access denied. Administrator access required.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
