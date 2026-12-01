package dao;

import model.User;

public class UserDAO
{
    public User findUser(String username,String password)
    {
        System.out.println("DAO Received:");
        System.out.println("Username : " + username);
        System.out.println("Password : " + password);

        return null;
    }
}
