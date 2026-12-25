package model;

public class ReportStatistic
{
    private final int id;
    private final String label;
    private final int count;

    public ReportStatistic(int id, String label, int count)
    {
        this.id = id;
        this.label = label;
        this.count = count;
    }

    public ReportStatistic(String label, int count)
    {
        this(0, label, count);
    }

    public int getId() { 
        return id; 
    }
    
    public String getLabel() { 
        return label; 
    
    }
    
    public int getCount() { 
        return count; 
    }
}
