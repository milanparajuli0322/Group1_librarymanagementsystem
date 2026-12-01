package controller;

import dao.UserDAO;

public class LoginController
{
    private final UserDAO userDAO;

    public LoginController()
    {
        userDAO = new UserDAO();
    }

    public boolean login(String username, String password)
    {
        System.out.println("-------------------");
        System.out.println("LOGIN REQUEST");
        System.out.println("Username : " + username);

        return userDAO.findUser(username, password);
    }
}
