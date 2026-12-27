import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class IncomeReport extends JFrame {

    public IncomeReport() {
        setTitle("Today's Income");
        setSize(450, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("Today's Income", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(106, 27, 154));
        lblTitle.setPreferredSize(new Dimension(450, 70));
        add(lblTitle, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Vehicle", "Type", "Amount (Rs.)"}, 0);
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setDefaultEditor(Object.class, null);
        add(new JScrollPane(table), BorderLayout.CENTER);

        int total = 0;
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT vehicle_number, vehicle_type, amount FROM parking_records " +
                            "WHERE DATE(exit_time) = CURDATE()");
            while (rs.next()) {
                int amount = rs.getInt("amount");
                total += amount;
                model.addRow(new Object[]{
                        rs.getString("vehicle_number"),
                        rs.getString("vehicle_type"),
                        amount
                });
            }
            con.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }

        JLabel lblTotal = new JLabel("Total: Rs. " + total, SwingConstants.CENTER);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotal.setPreferredSize(new Dimension(450, 50));
        add(lblTotal, BorderLayout.SOUTH);
    }
}