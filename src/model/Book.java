package model;

public class Book
{
    private int id;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private String publicationDate;
    private int qty;
    private String shelf;
    private String rack;
    private String section;
    private int borrowedCount;

    public Book(int id, String title, String author, String isbn,
            String category, String publicationDate, int qty)
    {
        this(id, title, author, isbn, category, publicationDate, qty,
                "", "", "", 0);
    }

    public Book(int id, String title, String author, String isbn,
            String category, String publicationDate, int qty,
            String shelf, String rack, String section)
    {
        this(id, title, author, isbn, category, publicationDate, qty,
                shelf, rack, section, 0);
    }

    public Book(int id, String title, String author, String isbn,
            String category, String publicationDate, int qty,
            String shelf, String rack, String section, int borrowedCount)
    {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.publicationDate = publicationDate;
        this.qty = qty;
        this.shelf = trimOrEmpty(shelf);
        this.rack = trimOrEmpty(rack);
        this.section = trimOrEmpty(section);
        this.borrowedCount = Math.max(0, borrowedCount);
    }

    private String trimOrEmpty(String value)
    {
        return value == null ? "" : value.trim();
    }

    public int getId() { 
        return id; 
    
    }
    
    public String getTitle() { 
        return title; 
    }
    
    public String getAuthor() { 
        return author; 
    }
    
    public String getIsbn() { 
        return isbn; 
    
    }
    
    public String getCategory() { 
        return category; 
    
    }
    public String getPublicationDate() { 
        return publicationDate; 
    }
    
    public int getQuantity() { 
        return qty; 
    }
    
    public int getBorrowedCount() { 
        return borrowedCount; 
    }
    
    public String getShelf() { 
        return shelf; 
    }
    
    public String getRack() { 
        return rack; 
    }
    
    public String getSection() { 
        return section; 
    }

    public String getAvailabilityStatus()
    {
        if (borrowedCount > 0)
        {
            return "Borrowed";
        }

        return qty > 0 ? "Available" : "Unavailable";
    }

    public String getLocation()
    {
        if (shelf.isEmpty() && rack.isEmpty() && section.isEmpty())
        {
            return "Not assigned";
        }

        return shelf + "-" + rack + "-" + section;
    }

    @Override
    public String toString()
    {
        return "Book[" + id + ": " + title + " by " + author + "]";
    }
}
