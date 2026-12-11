package group1_librarymanagementsystem;

import controller.LoginController;
import database.DatabaseInitializer;
import view.LoginFrame;
import javax.swing.SwingUtilities;

public class Group1_librarymanagementsystem
{
    public static void main(String[] args)
    {
        DatabaseInitializer.initialize();

        SwingUtilities.invokeLater(() ->
        {
            LoginFrame loginFrame = new LoginFrame();
            new LoginController(loginFrame);

            loginFrame.setLocationRelativeTo(null);
            loginFrame.setVisible(true);
        });
    }
}
