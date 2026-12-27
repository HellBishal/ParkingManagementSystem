import javax.swing.*;
import java.awt.*;

public class BackgroundPanel extends JPanel {

    private Image image;

    public BackgroundPanel() {
        setLayout(new BorderLayout());
        java.net.URL url = getClass().getResource("/parking.jpg");
        if (url != null) {
            image = new ImageIcon(url).getImage();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image != null) {
            g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            g.setColor(new Color(0, 0, 0, 100)); // slight dark layer
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}