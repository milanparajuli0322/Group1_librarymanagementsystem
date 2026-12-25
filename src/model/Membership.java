package model;

public class Membership
{
    private int id;
    private String typeName;
    private int borrowLimit;
    private int loanDays;

    public Membership(int id, String typeName, int borrowLimit, int loanDays)
    {
        this.id = id;
        this.typeName = typeName;
        this.borrowLimit = borrowLimit;
        this.loanDays = loanDays;
    }

    public int getId() { 
        return id; 
    }
    
    public String getTypeName() { 
        return typeName; 
    }
    
    public int getBorrowLimit() { 
        return borrowLimit; 
    
    }
    
    public int getLoanDays() { 
        return loanDays; 
    
    }
}
