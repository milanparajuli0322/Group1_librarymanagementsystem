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

    public Book(int id, String title, String author, String isbn, String category, String publicationDate, int qty)
    {
        this(id, title, author, isbn, category, publicationDate, qty, "", "", "");
    }

    public Book(int id, String title, String author, String isbn, String category, String publicationDate, int qty,
                String shelf, String rack, String section)
    {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.publicationDate = publicationDate;
        this.qty = qty;
        this.shelf = normalizeLocationPart(shelf);
        this.rack = normalizeLocationPart(rack);
        this.section = normalizeLocationPart(section);
    }

    private String normalizeLocationPart(String value)
    {
        return value == null ? "" : value.trim();
    }

    public int getId()
    {
        return id;
    }

    public String getTitle()
    {
        return title;
    }

    public String getAuthor()
    {
        return author;
    }

    public String getIsbn()
    {
        return isbn;
    }

    public String getCategory()
    {
        return category;
    }

    public String getPublicationDate()
    {
        return publicationDate;
    }

    public int getQuantity()
    {
        return qty;
    }

    public String getShelf()
    {
        return shelf;
    }

    public String getRack()
    {
        return rack;
    }

    public String getSection()
    {
        return section;
    }

    public String getLocation()
    {
        if (shelf.isEmpty() && rack.isEmpty() && section.isEmpty())
        {
            return "Not assigned";
        }

        return shelf + "-" + rack + "-" + section;
    }
}
