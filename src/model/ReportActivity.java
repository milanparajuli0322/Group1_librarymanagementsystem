package model;

public class ReportActivity
{
    private final String action;
    private final String date;

    public ReportActivity(String action, String date)
    {
        this.action = action;
        this.date = date;
    }

    public String getAction()
    {
        return action;
    }

    public String getDate()
    {
        return date;
    }
}
