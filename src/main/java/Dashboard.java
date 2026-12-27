import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle("Parking Management System - Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(Toolkit.getDefaultToolkit().getScreenSize());
        setExtendedState(JFrame.MAXIMIZED_BOTH); // full screen
        setLayout(new BorderLayout());

        // Header
        JLabel lblTitle = new JLabel("Parking Management System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 34));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(25, 118, 210));
        lblTitle.setPreferredSize(new Dimension(0, 100));
        add(lblTitle, BorderLayout.NORTH);

        // Background picture
        java.net.URL url = getClass().getResource("/parking.jpg");
        Image image = (url == null) ? null : new ImageIcon(url).getImage();

        JPanel background = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (image != null) {
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        add(background, BorderLayout.CENTER);

        // Buttons in the middle
        JPanel panel = new JPanel(new GridLayout(5, 1, 15, 15));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(500, 420));
        background.add(panel);

        JButton btnEntry = createButton("Vehicle Entry", new Color(46, 125, 50));
        JButton btnExit = createButton("Vehicle Exit", new Color(239, 108, 0));
        JButton btnSlots = createButton("View Slots", new Color(25, 118, 210));
        JButton btnIncome = createButton("Today's Income", new Color(106, 27, 154));
        JButton btnLogout = createButton("Logout", new Color(198, 40, 40));

        panel.add(btnEntry);
        panel.add(btnExit);
        panel.add(btnSlots);
        panel.add(btnIncome);
        panel.add(btnLogout);

        btnEntry.addActionListener(e -> new VehicleEntry().setVisible(true));
        btnExit.addActionListener(e -> new VehicleExit().setVisible(true));
        btnSlots.addActionListener(e -> new ViewSlots().setVisible(true));
        btnIncome.addActionListener(e -> new IncomeReport().setVisible(true));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginForm().setVisible(true);
        });
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 22));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        return btn;
    }
}