package group1_librarymanagementsystem;

import controller.LoginController;
import controller.SoundManager;
import database.DatabaseInitializer;
import view.LoginFrame;
import javax.swing.SwingUtilities;

public class Group1_librarymanagementsystem
{
    public static void main(String[] args)
    {
        DatabaseInitializer.initialize();

        SoundManager.playStartup();

        SwingUtilities.invokeLater(() ->
        {
            LoginFrame frame = new LoginFrame();
            new LoginController(frame);

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
