package controller;

import dao.UserDAO;

public class LoginController
{
    private final UserDAO userDAO;

    public LoginController()
    {
        userDAO = new UserDAO();
    }

    public void login(String username,String password)
    {
        System.out.println("-------------------");
        System.out.println("LOGIN REQUEST");
        System.out.println("Username : " + username);
        System.out.println("Password : " + password);

        userDAO.findUser(username,password);
    }
}
