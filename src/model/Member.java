package model;

public class Member
{
    private int id;
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private int membershipId;
    private String membershipType;
    private String status;

    public Member(int id, String memberId, String name, String email,
            String phone, String address, int membershipId,
            String membershipType, String status)
    {
        this.id = id;
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.membershipId = membershipId;
        this.membershipType = membershipType;
        this.status = status;
    }

    public int getId() { 
        return id; 
    }
    
    public String getMemberId() { 
        return memberId; 
    }
    
    public String getName() { 
        return name; 
    
    }
    
    public String getEmail() { 
        return email; 
    
    }
    
    public String getPhone() { 
        return phone; 
    
    }
    
    public String getAddress() { 
        return address; 
    }
    
    public int getMembershipId() { 
        return membershipId; 
    }
    
    public String getMembershipType() { 
        return membershipType; 
    }
    
    public String getStatus() { 
        return status; 
    }
}
