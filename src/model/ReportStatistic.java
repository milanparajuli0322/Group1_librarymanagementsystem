package model;

public class ReportStatistic
{
    private final String label;
    private final int count;

    public ReportStatistic(String label, int count)
    {
        this.label = label;
        this.count = count;
    }

    public String getLabel()
    {
        return label;
    }

    public int getCount()
    {
        return count;
    }
}
