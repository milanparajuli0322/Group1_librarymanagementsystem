package model;

public class DashboardStatistics
{
    private final int totalBooks;
    private final int totalMembers;
    private final int activeLoans;
    private final int overdueBooks;

    public DashboardStatistics(
            int totalBooks,
            int totalMembers,
            int activeLoans,
            int overdueBooks)
    {
        this.totalBooks = totalBooks;
        this.totalMembers = totalMembers;
        this.activeLoans = activeLoans;
        this.overdueBooks = overdueBooks;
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
}
