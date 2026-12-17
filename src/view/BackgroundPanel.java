package view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class BackgroundPanel extends JPanel
{
    private final Image backgroundImage;

    public BackgroundPanel(String resourcePath)
    {
        java.net.URL imageURL = getClass().getResource(resourcePath);

        if (imageURL != null)
        {
            backgroundImage = new ImageIcon(imageURL).getImage();
        }
        else
        {
            backgroundImage = null;
            System.err.println("Couldn't find wallpaper: " + resourcePath);
        }

        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        if (backgroundImage != null)
        {
            Graphics2D g2d = (Graphics2D) g.create();

            g2d.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            g2d.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            g2d.drawImage(
                    backgroundImage,
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    this
            );

            g2d.dispose();
        }
    }
}
