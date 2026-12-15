package model;

import java.sql.Timestamp;

public class Reservation {

    private final int id;
    private final int memberId;
    private final String memberName;
    private final int bookId;
    private final String bookTitle;
    private final Timestamp reservedAt;
    private final String status;

    public Reservation(
            int id,
            int memberId,
            String memberName,
            int bookId,
            String bookTitle,
            Timestamp reservedAt,
            String status) {

        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.reservedAt = reservedAt;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public int getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public Timestamp getReservedAt() {
        return reservedAt;
    }

    public String getStatus() {
        return status;
    }
}
