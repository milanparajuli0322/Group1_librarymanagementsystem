package model;

import java.time.LocalDate;

public class Borrowing
{
    private int id;
    private int memberId;
    private int bookId;
    private String memberName;
    private String memberCode;
    private String bookTitle;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private String status;

    public Borrowing(int id, int memberId, int bookId,
            String memberName, String memberCode, String bookTitle,
            LocalDate borrowDate, LocalDate dueDate, String status)
    {
        this.id = id;
        this.memberId = memberId;
        this.bookId = bookId;
        this.memberName = memberName;
        this.memberCode = memberCode;
        this.bookTitle = bookTitle;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public int getId()
    {
        return id;
    }

    public int getMemberId()
    {
        return memberId;
    }

    public int getBookId()
    {
        return bookId;
    }

    public String getMemberName()
    {
        return memberName;
    }

    public String getMemberCode()
    {
        return memberCode;
    }

    public String getBookTitle()
    {
        return bookTitle;
    }

    public LocalDate getBorrowDate()
    {
        return borrowDate;
    }

    public LocalDate getDueDate()
    {
        return dueDate;
    }

    public String getStatus()
    {
        return status;
    }
}
