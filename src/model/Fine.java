package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Fine
{
    private final int id;
    private final int memberId;
    private final Integer borrowingId;
    private final Integer reportId;
    private final String memberName;
    private final String memberCode;
    private final String reason;
    private final BigDecimal totalAmount;
    private final BigDecimal paidAmount;
    private final BigDecimal outstandingAmount;
    private final String status;
    private final LocalDateTime createdAt;

    public Fine(
            int id,
            int memberId,
            Integer borrowingId,
            Integer reportId,
            String memberName,
            String memberCode,
            String reason,
            BigDecimal totalAmount,
            BigDecimal paidAmount,
            BigDecimal outstandingAmount,
            String status,
            LocalDateTime createdAt)
    {
        this.id = id;
        this.memberId = memberId;
        this.borrowingId = borrowingId;
        this.reportId = reportId;
        this.memberName = memberName;
        this.memberCode = memberCode;
        this.reason = reason;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.outstandingAmount = outstandingAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId()
    {
        return id;
    }

    public int getMemberId()
    {
        return memberId;
    }

    public Integer getBorrowingId()
    {
        return borrowingId;
    }

    public Integer getReportId()
    {
        return reportId;
    }

    public String getMemberName()
    {
        return memberName;
    }

    public String getMemberCode()
    {
        return memberCode;
    }

    public String getReason()
    {
        return reason;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }

    public BigDecimal getPaidAmount()
    {
        return paidAmount;
    }

    public BigDecimal getOutstandingAmount()
    {
        return outstandingAmount;
    }

    public String getStatus()
    {
        return status;
    }

    public LocalDateTime getCreatedAt()
    {
        return createdAt;
    }
}
