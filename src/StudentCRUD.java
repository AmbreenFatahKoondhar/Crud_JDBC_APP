import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentCRUD extends JFrame {
    Connection con;
    PreparedStatement pst;
    ResultSet rs;
    JTable table;
    DefaultTableModel model;
    JTextField txtId, txtName;

    public StudentCRUD() {
        setTitle("🎓 Student Management System");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JLabel header = new JLabel("Student Management System", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setForeground(Color.WHITE);
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(10, 25, 74));
        headerPanel.add(header, BorderLayout.CENTER);
        headerPanel.add(new JLabel(new ImageIcon("logo.png")), BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);


        JPanel sidebar = new JPanel(new GridLayout(6, 1, 10, 10));
        sidebar.setBackground(new Color(10, 25, 74));
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.add(new JLabel(" MENU", JLabel.CENTER) {{
            setFont(new Font("Segoe UI", Font.BOLD, 18));
            setForeground(Color.WHITE);
        }});

        JButton btnInsert = createButton("➕ Insert", e -> insertStudent());
        JButton btnUpdate = createButton("✏ Update", e -> updateStudent());
        JButton btnDelete = createButton("🗑 Delete", e -> deleteStudent());
        JButton btnShow = createButton("📋 Show All", e -> fetchStudents());
        sidebar.add(btnInsert); sidebar.add(btnUpdate); sidebar.add(btnDelete); sidebar.add(btnShow);
        add(sidebar, BorderLayout.WEST);


        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        inputPanel.setBackground(new Color(230, 240, 255));
        txtId = new JTextField(8);
        txtName = new JTextField(20);
        inputPanel.add(new JLabel("ID:")); inputPanel.add(txtId);
        inputPanel.add(new JLabel("Name:")); inputPanel.add(txtName);
        add(inputPanel, BorderLayout.SOUTH);


        model = new DefaultTableModel(new String[]{"ID", "Name"}, 0);
        table = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(!isRowSelected(row) ? (row % 2 == 0 ? Color.WHITE : new Color(240, 245, 255)) : new Color(180, 200, 240));
                return c;
            }
        };
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        table.getTableHeader().setBackground(new Color(10, 25, 74));
        table.getTableHeader().setForeground(Color.WHITE);
        ((DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);


        connect();
        setVisible(true);
    }

    private JButton createButton(String text, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(25, 40, 100));
        btn.setForeground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(40, 70, 150)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(25, 40, 100)); }
        });
        return btn;
    }

    private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/practice", "root", "1228");
            System.out.println(" Database Connected.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void insertStudent() {
        executeUpdate("INSERT INTO students (name) VALUES (?)", txtName.getText(), -1, "🎉 Student Added!");
    }

    private void updateStudent() {
        executeUpdate("UPDATE students SET name=? WHERE id=?", txtName.getText(), Integer.parseInt(txtId.getText()), " Student Updated!");
    }

    private void deleteStudent() {
        executeUpdate("DELETE FROM students WHERE id=?", null, Integer.parseInt(txtId.getText()), "🗑 Student Deleted!");
    }

    private void fetchStudents() {
        try {
            model.setRowCount(0);
            rs = con.createStatement().executeQuery("SELECT * FROM students");
            while (rs.next()) model.addRow(new Object[]{rs.getInt("id"), rs.getString("name")});
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void executeUpdate(String sql, String name, int id, String successMsg) {
        try {
            pst = con.prepareStatement(sql);
            if (name != null) pst.setString(1, name);
            if (id != -1) pst.setInt(name != null ? 2 : 1, id);
            int rows = pst.executeUpdate();
            JOptionPane.showMessageDialog(this, rows > 0 ? successMsg : "⚠ ID not found!");
            fetchStudents();
            txtName.setText(""); txtId.setText("");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void main(String[] args) { new StudentCRUD(); }
}
