package model;

public class ReportActivity
{
    private final String username;
    private final String action;
    private final String details;
    private final String date;

    public ReportActivity(
            String username,
            String action,
            String details,
            String date)
    {
        this.username = username;
        this.action = action;
        this.details = details;
        this.date = date;
    }

    public ReportActivity(String action, String date)
    {
        this("", action, "", date);
    }

    public String getUsername()
    {
        return username;
    }

    public String getAction()
    {
        return action;
    }

    public String getDetails()
    {
        return details;
    }

    public String getDate()
    {
        return date;
    }
}
