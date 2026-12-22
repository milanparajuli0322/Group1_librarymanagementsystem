package controller;

import dao.DashboardDAO;
import model.DashboardStatistics;
import view.DashboardPanel;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.DecimalFormat;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardController
{
    private final DashboardPanel view;
    private final DashboardDAO dashboardDAO;

    public DashboardController(DashboardPanel view)
    {
        this.view = view;
        dashboardDAO = new DashboardDAO();

        initializeCards();
        initializeListeners();
        refreshDashboard();
    }

    private void initializeCards()
    {
        configureCard(
                view.getDashboardBookscard(),
                "0",
                "Total Books"
        );

        configureCard(
                view.getDashboardMemberscard(),
                "0",
                "Total Members"
        );

        configureCard(
                view.getDashboardActiveloanscard(),
                "0",
                "Active Loans"
        );

        configureCard(
                view.getDashboardOverduecard(),
                "0",
                "Overdue Books"
        );

        configureAmount("NPR 0.00");
    }

    private void configureCard(
            JPanel card,
            String value,
            String title)
    {
        card.removeAll();
        card.setLayout(new GridLayout(2, 1, 0, 5));
        card.setOpaque(true);

        JLabel valueLabel = new JLabel(
                value,
                SwingConstants.CENTER
        );

        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 30)
        );

        valueLabel.setForeground(Color.WHITE);

        JLabel titleLabel = new JLabel(
                title,
                SwingConstants.CENTER
        );

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        titleLabel.setForeground(Color.WHITE);

        card.add(valueLabel);
        card.add(titleLabel);

        card.revalidate();
        card.repaint();
    }

    private void configureAmount(String amount)
    {
        JPanel card = view.getDashboardFinespanel();

        card.removeAll();
        card.setLayout(new GridLayout(1, 1));
        card.setOpaque(false);
        card.setBackground(new Color(0, 0, 0, 0));

        JLabel amountLabel = new JLabel(
                amount,
                SwingConstants.CENTER
        );

        amountLabel.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        amountLabel.setForeground(Color.WHITE);
        amountLabel.setOpaque(false);

        card.add(amountLabel);

        card.revalidate();
        card.repaint();
    }

    private void initializeListeners()
    {
        view.addRefreshListener(e -> refreshDashboard());
    }

    public void refreshDashboard()
    {
        try
        {
            DashboardStatistics statistics =
                    dashboardDAO.getDashboardStatistics();

            updateCard(
                    view.getDashboardBookscard(),
                    statistics.getTotalBooks(),
                    "Total Books"
            );

            updateCard(
                    view.getDashboardMemberscard(),
                    statistics.getTotalMembers(),
                    "Total Members"
            );

            updateCard(
                    view.getDashboardActiveloanscard(),
                    statistics.getActiveLoans(),
                    "Active Loans"
            );

            updateCard(
                    view.getDashboardOverduecard(),
                    statistics.getOverdueBooks(),
                    "Overdue Books"
            );

            updateOutstandingFines();
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to load dashboard statistics.\n"
                    + "Please check the database connection.",
                    "Dashboard Loading Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateOutstandingFines()
    {
        java.math.BigDecimal outstanding =
                dashboardDAO.getTotalOutstandingFines();

        DecimalFormat formatter =
                new DecimalFormat("#,##0.00");

        configureAmount(
                "NPR " + formatter.format(outstanding)
        );
    }

    private void updateCard(
            JPanel card,
            int value,
            String title)
    {
        configureCard(
                card,
                String.valueOf(value),
                title
        );
    }
}
