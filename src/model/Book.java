package model;

public class Book {

    public int id;
    public String title;
    public String author;
    public String isbn;
    public String category;
    public String publicationDate;
    public int qty;
    public String status;

    public Book(int id, String title, String author,
                String isbn, String category,
                String publicationDate, int qty, String status) {

        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.publicationDate = publicationDate;
        this.qty = qty;
        this.status = status;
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

    public int getQty() {
        return qty;
    }

    public String getStatus() {
        return status;
    }
}
