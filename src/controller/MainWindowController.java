package controller;

import dao.FineDAO;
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
import view.FinesPanel;

import javax.swing.JOptionPane;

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
    private final FinesController finesController;

    public MainWindowController(MainWindow view)
    {
        this.view = view;
        userController = new UserController();

        new FineDAO().synchronizeOverdueFines();

        view.setContentLayout();

        DashboardPanel dashboardPanel = new DashboardPanel();
        view.getContentPanel().add(dashboardPanel, "DASHBOARD");
        view.showPage("DASHBOARD");
        dashboardController = new DashboardController(dashboardPanel);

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

        FinesPanel finesPanel = new FinesPanel();
        view.getContentPanel().add(finesPanel, "FINES");
        finesController = new FinesController(finesPanel);

        SettingsPanel settingsPanel = new SettingsPanel();
        view.getContentPanel().add(settingsPanel, "SETTINGS");

        SessionTimeoutManager sessionTimeoutManager =
                new SessionTimeoutManager(view);

        view.setStopTimeoutCallback(sessionTimeoutManager::stop);

        settingsController = new SettingsController(
                settingsPanel,
                sessionTimeoutManager
        );

        bindNavigationActions();

        sessionTimeoutManager.start();
    }

    private void bindNavigationActions()
    {
        view.addDashboardListener(e ->
        {
            SoundManager.playClick();
            view.showPage("DASHBOARD");
            dashboardController.refreshDashboard();
        });

        view.addBooksListener(e ->
        {
            SoundManager.playClick();
            view.showPage("BOOKS");
            bookController.refreshBooks();
        });

        view.addCategoriesListener(e ->
        {
            SoundManager.playClick();
            view.showPage("CATEGORIES");
        });

        view.addMembersListener(e ->
        {
            SoundManager.playClick();
            view.showPage("MEMBERS");
            membersController.refreshMembers();
        });

        view.addMembershipListener(e ->
        {
            SoundManager.playClick();

            if (userController.isAdministrator())
            {
                view.showPage("MEMBERSHIP");
            }
            else
            {
                warnAdminRequired();
            }
        });

        view.addBorrowingListener(e ->
        {
            SoundManager.playClick();
            view.showPage("BORROWING");
            borrowingController.refreshBorrowings();
        });

        view.addOverdueListener(e ->
        {
            SoundManager.playClick();
            view.showPage("OVERDUE");
        });

        view.addReservationsListener(e ->
        {
            SoundManager.playClick();
            view.showPage("RESERVATIONS");
            reservationController.refreshReservations();
        });

        view.addFinesListener(e ->
        {
            SoundManager.playClick();
            view.showPage("FINES");
            finesController.refreshFines();
        });

        view.addReportsListener(e ->
        {
            SoundManager.playClick();
            view.showPage("REPORTS");
            reportsController.refreshReports();
        });

        view.addAccountsListener(e ->
        {
            SoundManager.playClick();
            view.showPage("ACCOUNTS");
        });

        view.addSettingsListener(e ->
        {
            SoundManager.playClick();

            if (userController.isAdministrator())
            {
                view.showPage("SETTINGS");
            }
            else
            {
                warnAdminRequired();
            }
        });
    }

    private void warnAdminRequired()
    {
        JOptionPane.showMessageDialog(
                view,
                "Access denied. Administrator access required.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
