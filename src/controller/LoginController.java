package controller;

import dao.UserDAO;
import model.User;

public class LoginController
{
    private final UserDAO userDAO;

    public LoginController()
    {
        userDAO = new UserDAO();
    }

<<<<<<< HEAD
    public boolean login(String username, String password)
    {
        System.out.println("-------------------");
        System.out.println("LOGIN REQUEST");
        System.out.println("Username : " + username);

=======
    public User login(String username, String password)
    {
>>>>>>> deaa8d4 (feat : implement login and logout functionality)
        return userDAO.findUser(username, password);
    }
}
