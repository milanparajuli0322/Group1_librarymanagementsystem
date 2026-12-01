package view;

import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class BackgroundPanel extends JPanel 
{
    private final Image bg;

    public BackgroundPanel(String resourcePath) 
    {
        java.net.URL imgURL = getClass().getResource(resourcePath);
        if (imgURL != null) 
        {
            bg = new ImageIcon(imgURL).getImage();
        } 
        else 
        {
            bg = null;
            System.err.println("Couldn't find file: " + resourcePath);
        }
    }

    @Override
    protected void paintComponent(Graphics g) 
    {
        super.paintComponent(g);
        if (bg != null) {
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
