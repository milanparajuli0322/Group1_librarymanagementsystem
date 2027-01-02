package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class FinePayment
{
    private final int id;
    private final int fineId;
    private final BigDecimal amount;
    private final String paymentMethod;
    private final String reference;
    private final String notes;
    private final Integer recordedBy;
    private final String recordedByUsername;
    private final LocalDateTime paymentDate;

    public FinePayment(int id, int fineId, BigDecimal amount,
            String paymentMethod, String reference, String notes,
            Integer recordedBy, String recordedByUsername,
            LocalDateTime paymentDate)
    {
        this.id = id;
        this.fineId = fineId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.reference = reference;
        this.notes = notes;
        this.recordedBy = recordedBy;
        this.recordedByUsername = recordedByUsername;
        this.paymentDate = paymentDate;
    }

    public int getId() { 
        return id; 
    }
    
    public int getFineId() { 
        return fineId; 
    }
    
    public BigDecimal getAmount() { 
        return amount; 
    }
    
    public String getPaymentMethod() { 
        return paymentMethod; 
    
    }
    
    public String getReference() { 
        return reference; 
    
    }
    
    public String getNotes() { 
        return notes; 
    }
    
    public Integer getRecordedBy() { 
        return recordedBy; 
    }
    
    public String getRecordedByUsername() { 
        return recordedByUsername; 
    
    }
    
    public LocalDateTime getPaymentDate() { 
        return paymentDate; 
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof FinePayment)) return false;
        FinePayment other = (FinePayment) o;
        return id == other.id;
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(id);
    }
}
