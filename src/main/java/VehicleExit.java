import javax.swing.*;
import java.awt.*;
import java.io.PrintWriter;
import java.sql.*;

public class VehicleExit extends JFrame {

    JTextField txtVehicleNumber;
    String paymentMethod;

    // Charges per hour
    static final int CAR_RATE = 50;
    static final int BIKE_RATE = 20;

    public VehicleExit() {
        setTitle("Vehicle Exit");
        setSize(450, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("Vehicle Exit", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(239, 108, 0));
        lblTitle.setPreferredSize(new Dimension(450, 70));
        add(lblTitle, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(4, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 60, 10, 60));
        txtVehicleNumber = new JTextField();
        panel.add(new JLabel("Vehicle Number"));
        panel.add(txtVehicleNumber);
        panel.add(new JLabel("Rates: Car Rs. " + CAR_RATE + "/hr, Bike Rs. " + BIKE_RATE + "/hr"));
        add(panel, BorderLayout.CENTER);

        JButton btnExit = new JButton("Calculate & Pay");
        btnExit.setFont(new Font("Arial", Font.BOLD, 16));
        btnExit.setBackground(new Color(239, 108, 0));
        btnExit.setForeground(Color.WHITE);
        btnExit.setOpaque(true);
        btnExit.setBorderPainted(false);
        btnExit.setPreferredSize(new Dimension(450, 60));
        add(btnExit, BorderLayout.SOUTH);

        btnExit.addActionListener(e -> processExit());
        getRootPane().setDefaultButton(btnExit);
    }

    private void processExit() {
        String vehicleNumber = txtVehicleNumber.getText().trim();
        if (vehicleNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the vehicle number");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps1 = con.prepareStatement(
                    "SELECT record_id, slot_id, vehicle_type, entry_time, NOW() AS now_time, " +
                            "TIMESTAMPDIFF(MINUTE, entry_time, NOW()) AS mins " +
                            "FROM parking_records WHERE vehicle_number=? AND exit_time IS NULL");
            ps1.setString(1, vehicleNumber);
            ResultSet rs = ps1.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "No parked vehicle found with this number");
                return;
            }

            int recordId = rs.getInt("record_id");
            int slotId = rs.getInt("slot_id");
            String type = rs.getString("vehicle_type");
            Timestamp entry = rs.getTimestamp("entry_time");
            Timestamp exit = rs.getTimestamp("now_time");
            int hours = Math.max(1, (int) Math.ceil(rs.getInt("mins") / 60.0));
            int amount = hours * (type.equals("Car") ? CAR_RATE : BIKE_RATE);

            if (!paymentReceived(vehicleNumber, hours, amount)) {
                return; // vehicle stays parked
            }

            PreparedStatement ps2 = con.prepareStatement(
                    "UPDATE parking_records SET exit_time=?, amount=? WHERE record_id=?");
            ps2.setTimestamp(1, exit);
            ps2.setInt(2, amount);
            ps2.setInt(3, recordId);
            ps2.executeUpdate();

            PreparedStatement ps3 = con.prepareStatement(
                    "UPDATE slots SET status='Free' WHERE slot_id=?");
            ps3.setInt(1, slotId);
            ps3.executeUpdate();

            showReceipt(recordId,
                    "===== PARKING RECEIPT =====\n" +
                            "Receipt No : " + recordId + "\n" +
                            "Vehicle    : " + vehicleNumber + " (" + type + ")\n" +
                            "Entry      : " + entry + "\n" +
                            "Exit       : " + exit + "\n" +
                            "Hours      : " + hours + "\n" +
                            "Amount     : Rs. " + amount + "\n" +
                            "Paid by    : " + paymentMethod + "\n" +
                            "===========================\n" +
                            "Thank you, visit again!\n");
            txtVehicleNumber.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void showReceipt(int recordId, String receipt) {
        JTextArea area = new JTextArea(receipt);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setEditable(false);
        String[] options = {"Save Receipt", "Close"};

        int choice = JOptionPane.showOptionDialog(this, area, "Receipt",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            String fileName = "receipt_" + recordId + ".txt";
            try (PrintWriter out = new PrintWriter(fileName)) {
                out.print(receipt);
                new java.io.File(fileName).setReadOnly();
                JOptionPane.showMessageDialog(this, "Saved as " + fileName);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage());
            }
        }
    }

    private boolean paymentReceived(String vehicleNumber, int hours, int amount) {
        String message = "Vehicle: " + vehicleNumber + "\nHours: " + hours + "\nAmount: Rs. " + amount;
        String[] options = {"Cash", "Show QR", "Cancel"};

        int choice = JOptionPane.showOptionDialog(this, message, "Payment",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            paymentMethod = "Cash";
            return true;
        }
        if (choice == 1) {
            paymentMethod = "QR";
            return showQR(amount);
        }
        return false;
    }

    private boolean showQR(int amount) {
        JLabel info = new JLabel("Scan to pay Rs. " + amount + ". Payment received?");
        java.net.URL url = getClass().getResource("/qr.png");
        if (url != null) {
            Image qr = new ImageIcon(url).getImage()
                    .getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            info.setIcon(new ImageIcon(qr));
            info.setHorizontalTextPosition(SwingConstants.CENTER);
            info.setVerticalTextPosition(SwingConstants.BOTTOM);
        }
        return JOptionPane.showConfirmDialog(this, info, "QR Payment",
                JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.YES_OPTION;
    }
}