import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class VehicleEntry extends JFrame {

    JTextField txtVehicleNumber;
    JComboBox<String> cmbType;
    JComboBox<String> cmbSlot;
    JButton btnSave;

    public VehicleEntry() {
        setTitle("Vehicle Entry");
        setSize(450, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JLabel lblTitle = new JLabel("Vehicle Entry", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(46, 125, 50));
        lblTitle.setPreferredSize(new Dimension(450, 70));
        add(lblTitle, BorderLayout.NORTH);

        // Form panel
        JPanel panel = new JPanel(new GridLayout(6, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 60, 10, 60));
        panel.setBackground(new Color(245, 247, 250));

        txtVehicleNumber = new JTextField();
        txtVehicleNumber.setFont(new Font("Arial", Font.PLAIN, 15));
        cmbType = new JComboBox<>(new String[]{"Car", "Bike"});
        cmbType.setFont(new Font("Arial", Font.PLAIN, 15));
        cmbSlot = new JComboBox<>();
        cmbSlot.setFont(new Font("Arial", Font.PLAIN, 15));

        panel.add(createLabel("Vehicle Number"));
        panel.add(txtVehicleNumber);
        panel.add(createLabel("Vehicle Type"));
        panel.add(cmbType);
        panel.add(createLabel("Free Slot"));
        panel.add(cmbSlot);
        add(panel, BorderLayout.CENTER);

        // Button panel
        JPanel btnPanel = new JPanel(new GridLayout(1, 1));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 60, 30, 60));
        btnPanel.setBackground(new Color(245, 247, 250));

        btnSave = new JButton("Save Entry");
        btnSave.setFont(new Font("Arial", Font.BOLD, 16));
        btnSave.setBackground(new Color(46, 125, 50));
        btnSave.setForeground(Color.WHITE);
        btnSave.setOpaque(true);
        btnSave.setBorderPainted(false);
        btnSave.setFocusPainted(false);
        btnPanel.add(btnSave);
        add(btnPanel, BorderLayout.SOUTH);

        cmbType.addActionListener(e -> loadFreeSlots());
        btnSave.addActionListener(e -> saveEntry());

        loadFreeSlots();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 15));
        return lbl;
    }

    private void loadFreeSlots() {
        cmbSlot.removeAllItems();
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT slot_number FROM slots WHERE vehicle_type=? AND status='Free'");
            ps.setString(1, cmbType.getSelectedItem().toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbSlot.addItem(rs.getString("slot_number"));
            }
            con.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void saveEntry() {
        String vehicleNumber = txtVehicleNumber.getText().trim();
        String type = cmbType.getSelectedItem().toString();

        if (vehicleNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the vehicle number");
            return;
        }
        if (cmbSlot.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No free slot available for " + type);
            return;
        }
        String slotNumber = cmbSlot.getSelectedItem().toString();

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement check = con.prepareStatement(
                    "SELECT record_id FROM parking_records WHERE vehicle_number=? AND exit_time IS NULL");
            check.setString(1, vehicleNumber);
            ResultSet checkRs = check.executeQuery();
            if (checkRs.next()) {
                JOptionPane.showMessageDialog(this, "This vehicle is already parked");
                con.close();
                return;
            }

            PreparedStatement ps1 = con.prepareStatement(
                    "SELECT slot_id FROM slots WHERE slot_number=?");
            ps1.setString(1, slotNumber);
            ResultSet rs = ps1.executeQuery();
            rs.next();
            int slotId = rs.getInt("slot_id");

            PreparedStatement ps2 = con.prepareStatement(
                    "INSERT INTO parking_records (vehicle_number, vehicle_type, slot_id, entry_time) " +
                            "VALUES (?, ?, ?, NOW())");
            ps2.setString(1, vehicleNumber);
            ps2.setString(2, type);
            ps2.setInt(3, slotId);
            ps2.executeUpdate();

            PreparedStatement ps3 = con.prepareStatement(
                    "UPDATE slots SET status='Occupied' WHERE slot_id=?");
            ps3.setInt(1, slotId);
            ps3.executeUpdate();

            con.close();
            JOptionPane.showMessageDialog(this, "Entry saved! Slot " + slotNumber + " assigned.");
            txtVehicleNumber.setText("");
            loadFreeSlots();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}