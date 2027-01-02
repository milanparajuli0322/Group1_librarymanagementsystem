package model;

public class User
{
    private int id;
    private String username;
    private String email;
    private String password;
    private String role;
    private String status;

    public User()
    {
    }

    public User(int id, String username, String email, String password)
    {
        this(id, username, email, password, "LIBRARIAN", "ACTIVE");
    }

    public User(int id, String username, String email, String password, String role)
    {
        this(id, username, email, password, role, "ACTIVE");
    }

    public User(int id, String username, String email, String password,
            String role, String status)
    {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
    }

    public static Builder builder()
    {
        return new Builder();
    }

    public static class Builder
    {
        private int id;
        private String username;
        private String email;
        private String password;
        private String role = "LIBRARIAN";
        private String status = "ACTIVE";

        public Builder id(int id) { 
            this.id = id; 
            return this; 
        }

        public Builder username(String u) { 
            this.username = u; 
            return this; 
        }

        public Builder email(String e) { 
            this.email = e; 
            return this; 
        }

        public Builder password(String p) { 
            this.password = p; 
            return this; 
        }

        public Builder role(String r) { 
            this.role = r; 
            return this; 
        }

        public Builder status(String s) { 
            this.status = s; 
            return this; 
        }

        public User build()
        {
            return new User(id, username, email, password, role, status);
        }
    }

    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    
    }

    public String getUsername() { 
        return username; 
    }
    
    public void setUsername(String username) { 
        this.username = username; 
    
    }

    public String getEmail() { 
        return email; 
    }
    
    public void setEmail(String email) { 
        this.email = email; 
    
    }

    public String getPassword() { 
        return password; 
    }
    
    public void setPassword(String password) { 
        this.password = password; 
    
    }

    public String getRole() { 
        return role; 
    }
    
    public void setRole(String role) { 
        this.role = role; 
    
    }

    public String getStatus() { 
        return status; 
    }
    
    public void setStatus(String status) { 
        this.status = status; 
    
    }
}
