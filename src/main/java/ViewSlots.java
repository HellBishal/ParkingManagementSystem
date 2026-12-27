import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewSlots extends JFrame {

    DefaultTableModel model;
    JTable table;
    JButton btnRefresh;

    public ViewSlots() {
        setTitle("Parking Slots");
        setSize(450, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JLabel lblTitle = new JLabel("Parking Slots", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(25, 118, 210));
        lblTitle.setPreferredSize(new Dimension(450, 70));
        add(lblTitle, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new String[]{"Slot", "Type", "Status"}, 0);
        table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 15));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
        table.setDefaultEditor(Object.class, null); // users can't edit cells
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Button
        btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 16));
        btnRefresh.setBackground(new Color(25, 118, 210));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setOpaque(true);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setFocusPainted(false);
        add(btnRefresh, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadSlots());

        loadSlots();
    }

    private void loadSlots() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT slot_number, vehicle_type, status FROM slots ORDER BY slot_id");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("slot_number"),
                        rs.getString("vehicle_type"),
                        rs.getString("status")
                });
            }
            con.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}