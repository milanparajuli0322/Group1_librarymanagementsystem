package model;

import java.math.BigDecimal;

public class DashboardStatistics
{
    private final int totalBooks;
    private final int totalMembers;
    private final int activeLoans;
    private final int overdueBooks;
    private final BigDecimal outstandingFines;

    public DashboardStatistics(
            int totalBooks,
            int totalMembers,
            int activeLoans,
            int overdueBooks)
    {
        this(
                totalBooks,
                totalMembers,
                activeLoans,
                overdueBooks,
                BigDecimal.ZERO
        );
    }

    public DashboardStatistics(
            int totalBooks,
            int totalMembers,
            int activeLoans,
            int overdueBooks,
            BigDecimal outstandingFines)
    {
        this.totalBooks = totalBooks;
        this.totalMembers = totalMembers;
        this.activeLoans = activeLoans;
        this.overdueBooks = overdueBooks;
        this.outstandingFines = outstandingFines == null
                ? BigDecimal.ZERO
                : outstandingFines;
    }

    public int getTotalBooks()
    {
        return totalBooks;
    }

    public int getTotalMembers()
    {
        return totalMembers;
    }

    public int getActiveLoans()
    {
        return activeLoans;
    }

    public int getOverdueBooks()
    {
        return overdueBooks;
    }

    public BigDecimal getOutstandingFines()
    {
        return outstandingFines;
    }
}
