package group1_librarymanagementsystem;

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
            loginFrame.setLocationRelativeTo(null);
            loginFrame.setVisible(true);
        });
    }
}

