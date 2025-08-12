// TaskManager.java
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * TaskManager
 * - Stores tasks in SQLite (tasks.db)
 * - Fields: id, name, due_date (yyyy-MM-dd), priority (High/Medium/Low), status (Pending/Completed)
 * - Clean light UI, filters, mark completed, delete, bar chart by priority
 */
public class TaskManager extends JFrame {

    // UI components
    private final JTextField nameField = new JTextField();
    private final JTextField dueDateField = new JTextField(); // format yyyy-MM-dd
    private final JComboBox<String> priorityBox = new JComboBox<>(new String[]{"High 🔴", "Medium 🟠", "Low 🟢"});
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending ⏳", "Completed ✅"});
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> filterPriorityBox = new JComboBox<>(new String[]{"All", "High 🔴", "Medium 🟠", "Low 🟢"});
    private final JComboBox<String> filterStatusBox = new JComboBox<>(new String[]{"All", "Pending ⏳", "Completed ✅"});

    // DB
    private Connection conn;

    private final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public TaskManager() {
        super("🗂️ Task Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- Light theme ----------
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("ComboBox.font", new Font("Segoe UI", Font.PLAIN, 13));

        // ---------- Header ----------
        JLabel header = new JLabel("🗂️ Task Manager", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setOpaque(true);
        header.setBackground(new Color(0, 123, 255));
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        add(header, BorderLayout.NORTH);

        // ---------- Left: Add Task Panel ----------
        JPanel left = new JPanel();
        left.setLayout(new GridBagLayout());
        left.setBackground(new Color(250, 250, 250));
        left.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        left.add(new JLabel("Task name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        left.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        left.add(new JLabel("Due date (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        dueDateField.setToolTipText("Format: yyyy-MM-dd");
        left.add(dueDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        left.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        left.add(priorityBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        left.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        left.add(statusBox, gbc);

        JButton addBtn = new JButton("➕ Add Task");
        addBtn.setBackground(new Color(40, 167, 69));
        addBtn.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        left.add(addBtn, gbc);

        add(left, BorderLayout.WEST);

        // ---------- Center: Table ----------
        String[] cols = {"ID", "Task", "Due Date", "Priority", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        // hide ID column (index 0)
        table.removeColumn(table.getColumnModel().getColumn(0));
        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        // Row coloring: overdue = light red, completed = light green
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                // get model row because ID column hidden
                int modelRow = t.convertRowIndexToModel(row);
                String due = (String) tableModel.getValueAt(modelRow, 2);
                String status = (String) tableModel.getValueAt(modelRow, 4);
                Color bg = Color.WHITE;
                if (status.toLowerCase().contains("completed")) {
                    bg = new Color(220, 245, 220);
                } else {
                    try {
                        LocalDate dueDate = LocalDate.parse(due, DATE_FMT);
                        if (dueDate.isBefore(LocalDate.now())) {
                            bg = new Color(255, 230, 230);
                        } else {
                            bg = (modelRow % 2 == 0) ? Color.WHITE : new Color(250, 250, 250);
                        }
                    } catch (DateTimeParseException e) {
                        bg = (modelRow % 2 == 0) ? Color.WHITE : new Color(250, 250, 250);
                    }
                }
                if (isSelected) {
                    c.setBackground(new Color(180, 210, 235));
                } else {
                    c.setBackground(bg);
                }
                return c;
            }
        });

        // enable sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // ---------- Bottom: Actions ----------
        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton deleteBtn = new JButton("❌ Delete Task");
        JButton completeBtn = new JButton("✅ Mark Completed");
        JButton chartBtn = new JButton("📊 Show Bar Chart");
        JButton resetFilterBtn = new JButton("↩ Reset Filters");
        JButton filterBtn = new JButton("🔍 Apply Filters");

        bottom.add(deleteBtn);
        bottom.add(completeBtn);
        bottom.add(new JLabel("Priority:"));
        bottom.add(filterPriorityBox);
        bottom.add(new JLabel("Status:"));
        bottom.add(filterStatusBox);
        bottom.add(filterBtn);
        bottom.add(resetFilterBtn);
        bottom.add(chartBtn);

        add(bottom, BorderLayout.SOUTH);

        // ---------- DB Setup ----------
        connectDatabase();
        createTableIfNotExists();
        loadTasksFromDB();

        // ---------- Listeners ----------
        addBtn.addActionListener(e -> onAddTask());
        deleteBtn.addActionListener(e -> onDeleteTask());
        completeBtn.addActionListener(e -> onMarkCompleted());
        filterBtn.addActionListener(e -> applyFilters());
        resetFilterBtn.addActionListener(e -> {
            filterPriorityBox.setSelectedIndex(0);
            filterStatusBox.setSelectedIndex(0);
            loadTasksFromDB();
        });
        chartBtn.addActionListener(e -> showBarChart());

        // double-click to toggle completed
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onMarkCompleted();
                }
            }
        });

        // Enter key on nameField should focus dueDate
        nameField.addActionListener(e -> dueDateField.requestFocusInWindow());
    }

    // ---------- Database helpers ----------
    private void connectDatabase() {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:tasks.db");
        } catch (SQLException ex) {
            showError("Database connection failed: " + ex.getMessage());
        }
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "due_date TEXT, " +
                "priority TEXT, " +
                "status TEXT)";
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException ex) {
            showError("Failed to create table: " + ex.getMessage());
        }
    }

    private void loadTasksFromDB() {
        tableModel.setRowCount(0);
        String sql = "SELECT id, name, due_date, priority, status FROM tasks ORDER BY due_date ASC";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("due_date"),
                        rs.getString("priority"),
                        rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load tasks: " + ex.getMessage());
        }
    }

    private void reloadWithFilters(String priorityFilter, String statusFilter) {
        tableModel.setRowCount(0);
        StringBuilder sql = new StringBuilder("SELECT id, name, due_date, priority, status FROM tasks WHERE 1=1");
        if (!"All".equals(priorityFilter)) {
            sql.append(" AND priority = ?");
        }
        if (!"All".equals(statusFilter)) {
            sql.append(" AND status = ?");
        }
        sql.append(" ORDER BY due_date ASC");
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (!"All".equals(priorityFilter)) {
                ps.setString(idx++, priorityFilter.split(" ")[0]); // "High 🔴" -> "High"
            }
            if (!"All".equals(statusFilter)) {
                ps.setString(idx++, statusFilter.split(" ")[0]); // "Pending ⏳" -> "Pending"
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("due_date"),
                            rs.getString("priority"),
                            rs.getString("status")
                    });
                }
            }
        } catch (SQLException ex) {
            showError("Failed to apply filters: " + ex.getMessage());
        }
    }

    // ---------- Actions ----------
    private void onAddTask() {
        String name = nameField.getText().trim();
        String due = dueDateField.getText().trim();
        String priority = ((String)priorityBox.getSelectedItem()).split(" ")[0]; // "High 🔴" -> "High"
        String status = ((String)statusBox.getSelectedItem()).split(" ")[0];

        if (name.isEmpty()) { showError("Task name cannot be empty."); return; }
        if (!due.isEmpty()) {
            try { LocalDate.parse(due, DATE_FMT); } catch (DateTimeParseException ex) {
                showError("Due date must be in yyyy-MM-dd format (or leave empty)."); return;
            }
        }

        String sql = "INSERT INTO tasks(name, due_date, priority, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, due.isEmpty() ? "" : due);
            ps.setString(3, priority);
            ps.setString(4, status);
            ps.executeUpdate();
            loadTasksFromDB();
            // clear inputs
            nameField.setText("");
            dueDateField.setText("");
            priorityBox.setSelectedIndex(1);
            statusBox.setSelectedIndex(0);
        } catch (SQLException ex) {
            showError("Failed to add task: " + ex.getMessage());
        }
    }

    private void onDeleteTask() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { showError("Select a task to delete."); return; }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete task: \"" + name + "\" ?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM tasks WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadTasksFromDB();
        } catch (SQLException ex) {
            showError("Failed to delete: " + ex.getMessage());
        }
    }

    private void onMarkCompleted() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { showError("Select a task to mark completed."); return; }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        try (PreparedStatement ps = conn.prepareStatement("UPDATE tasks SET status = 'Completed' WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadTasksFromDB();
        } catch (SQLException ex) {
            showError("Failed to update: " + ex.getMessage());
        }
    }

    private void applyFilters() {
        String p = (String) filterPriorityBox.getSelectedItem();
        String s = (String) filterStatusBox.getSelectedItem();
        reloadWithFilters(p, s);
    }

    @SuppressWarnings("unchecked")
    private void showBarChart() {
        // Build counts
        int high = 0, med = 0, low = 0;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT priority, COUNT(*) as c FROM tasks GROUP BY priority")) {
            while (rs.next()) {
                String p = rs.getString("priority");
                int c = rs.getInt("c");
                if ("High".equalsIgnoreCase(p)) high = c;
                else if ("Medium".equalsIgnoreCase(p)) med = c;
                else if ("Low".equalsIgnoreCase(p)) low = c;
            }
        } catch (SQLException ex) {
            showError("Failed to build chart data: " + ex.getMessage());
            return;
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(high, "Tasks", "High 🔴");
        dataset.addValue(med, "Tasks", "Medium 🟠");
        dataset.addValue(low, "Tasks", "Low 🟢");

        JFreeChart chart = ChartFactory.createBarChart(
                "Tasks by Priority",
                "Priority",
                "Count",
                dataset
        );

        ChartFrame frame = new ChartFrame("Task Summary", chart);
        frame.pack();
        frame.setLocationRelativeTo(this);
        frame.setVisible(true);
    }

    // ---------- Utilities ----------
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TaskManager app = new TaskManager();
            app.setVisible(true);
        });
    }
}
