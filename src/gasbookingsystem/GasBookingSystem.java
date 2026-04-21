package gasbookingsystem;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.jdatepicker.impl.*;
import java.util.Properties;
import javax.swing.table.DefaultTableModel;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.awt.print.PrinterException; 




public class GasBookingSystem {
    private JFrame frame;
    private JTabbedPane tabbedPane;
    private JTextField usernameField, passwordField;
    private JTextArea historyArea, invoiceArea;
    private Connection conn;
   
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtRegName;
    private JTextField txtRegUsername;
    private JPasswordField txtRegPassword;
    private JPasswordField txtConfirmPassword;
    private String loggedInUser = null;

    private JTable trackingTable;
    private DefaultTableModel trackingTableModel;
    private JLabel statusLabel;
   // private String loggedInUser; // Ensure this variable holds the current username
    private static final String DB_URL = "jdbc:mysql://localhost:3306/gas_booking";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";
    




    public GasBookingSystem() {
        initializeDB();
        createGUI();
    }

    private void initializeDB() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/gas_booking", "root", "root");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createGUI() {
    frame = new JFrame("Gas Booking System");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(600, 400);
    frame.setLayout(new BorderLayout());

    tabbedPane = new JTabbedPane();
    
    // Initially, only the Login/Register tab is visible
    tabbedPane.addTab("Login", createLoginPanel());
    tabbedPane.addTab("Register", createRegisterPanel());

    // Other tabs (disabled initially)
    tabbedPane.addTab("Book Gas", createBookingPanel());
    tabbedPane.addTab("Track Booking", createTrackingPanel());
    tabbedPane.addTab("History", createHistoryPanel());
    tabbedPane.addTab("Invoice", createInvoicePanel());

    enableTabs(false); // Disable booking-related tabs until login
    
    frame.add(tabbedPane, BorderLayout.CENTER);
    frame.setVisible(true);
}


    private JPanel createLoginPanel() {
    JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

    JLabel lblUsername = new JLabel("Username:");
    JTextField txtUsername = new JTextField(20);

    JLabel lblPassword = new JLabel("Password:");
    JPasswordField txtPassword = new JPasswordField(20);

    JButton btnLogin = new JButton("Login");

    // Corrected ActionListener for Login Button
    btnLogin.addActionListener(e -> {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        loginUser(username, password); // ✅ Correct method call with arguments
    });

    panel.add(lblUsername);
    panel.add(txtUsername);
    panel.add(lblPassword);
    panel.add(txtPassword);
    panel.add(new JLabel()); // Empty space for alignment
    panel.add(btnLogin);

    return panel;
}

   

private void loginUser(String username, String password) {
    String query = "SELECT * FROM users WHERE username=? AND password=?";

    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/gas_booking", "root", "root");
         PreparedStatement stmt = conn.prepareStatement(query)) {

        stmt.setString(1, username);
        stmt.setString(2, password);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            loggedInUser = username;  // ✅ Store the username after login
            JOptionPane.showMessageDialog(null, "Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
            enableTabs(true); // Unlock features after login
            tabbedPane.setSelectedIndex(1); // Switch to "Book Gas" tab
        } else {
            JOptionPane.showMessageDialog(null, "Invalid Username or Password!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null, "Database Connection Error!", "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2));

        JLabel lblName = new JLabel("Full Name:");
        txtRegName = new JTextField(20);

        JLabel lblUsername = new JLabel("Username:");
        txtRegUsername = new JTextField(20);

        JLabel lblPassword = new JLabel("Password:");
        txtRegPassword = new JPasswordField(20);

        JLabel lblConfirmPassword = new JLabel("Confirm Password:");
        txtConfirmPassword = new JPasswordField(20);

        JButton btnRegister = new JButton("Register");

        btnRegister.addActionListener(e -> registerUser()); // ✅ Call registerUser()

        panel.add(lblName);
        panel.add(txtRegName);
        panel.add(lblUsername);
        panel.add(txtRegUsername);
        panel.add(lblPassword);
        panel.add(txtRegPassword);
        panel.add(lblConfirmPassword);
        panel.add(txtConfirmPassword);
        panel.add(new JLabel()); // Empty space
        panel.add(btnRegister);
        
        return panel;

    }
    
    private void registerUser() {
    String name = txtRegName.getText().trim();
    String username = txtRegUsername.getText().trim();
    String password = new String(txtRegPassword.getPassword());
    String confirmPassword = new String(txtConfirmPassword.getPassword());

    // ✅ Validation: Ensure fields are not empty
    if (name.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
        JOptionPane.showMessageDialog(null, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // ✅ Validation: Check if passwords match
    if (!password.equals(confirmPassword)) {
        JOptionPane.showMessageDialog(null, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // ✅ Database Insertion Logic
    String checkUserQuery = "SELECT * FROM users WHERE username = ?";
    String insertQuery = "INSERT INTO users (name, username, password) VALUES (?, ?, ?)";

    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/gas_booking", "root", "root");
         PreparedStatement checkStmt = conn.prepareStatement(checkUserQuery);
         PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {

        // Check if username already exists
        checkStmt.setString(1, username);
        ResultSet rs = checkStmt.executeQuery();
        if (rs.next()) {
            JOptionPane.showMessageDialog(null, "Username already taken!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Insert new user
        insertStmt.setString(1, name);
        insertStmt.setString(2, username);
        insertStmt.setString(3, password);
        insertStmt.executeUpdate();

        JOptionPane.showMessageDialog(null, "Registration Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);

        // Optionally, clear fields after registration
        txtRegName.setText("");
        txtRegUsername.setText("");
        txtRegPassword.setText("");
        txtConfirmPassword.setText("");

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null, "Database Error!", "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    
    

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 2, 10, 10));

        // Gas Type Dropdown
        JLabel lblGasType = new JLabel("Select Gas Type:");
        String[] gasTypes = {"LPG", "PNG"};
        JComboBox<String> cmbGasType = new JComboBox<>(gasTypes);

        // Address Input
        JLabel lblAddress = new JLabel("Enter Address:");
        JTextField txtAddress = new JTextField(20);

        // Date Picker for Delivery Date
        JLabel lblDeliveryDate = new JLabel("Select Delivery Date:");
        UtilDateModel model = new UtilDateModel();
        Properties p = new Properties();
        p.put("text.today", "Today");
        p.put("text.month", "Month");
        p.put("text.year", "Year");

        JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
        JDatePickerImpl datePicker = new JDatePickerImpl(datePanel, new DateLabelFormatter());

        // Book Gas Button
        JButton btnBook = new JButton("Book Gas Cylinder");
        btnBook.addActionListener(e -> bookGasCylinder((String) cmbGasType.getSelectedItem(), txtAddress.getText(), model));

        // Adding Components
        panel.add(lblGasType);
        panel.add(cmbGasType);
        panel.add(lblAddress);
        panel.add(txtAddress);
        panel.add(lblDeliveryDate);
        panel.add(datePicker);
        panel.add(new JLabel());  // Empty space
        panel.add(btnBook);

        return panel;
}
    
    private void bookGasCylinder(String gasType, String address, UtilDateModel model) {
    if (loggedInUser == null || loggedInUser.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "Please log in first!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    if (address.trim().isEmpty()) {
        JOptionPane.showMessageDialog(frame, "Address cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    if (model.getValue() == null) {
        JOptionPane.showMessageDialog(frame, "Please select a delivery date!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Format Date
    String deliveryDate = new SimpleDateFormat("yyyy-MM-dd").format(model.getValue());

    // Calculate Price
    double price = gasType.equals("LPG") ? 750.00 : 850.00;

    // Database Insert
    String query = "INSERT INTO bookings (username, gas_type, delivery_date, status, address, price) VALUES (?, ?, ?, ?, ?, ?)";

    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/gas_booking", "root", "root");
         PreparedStatement stmt = conn.prepareStatement(query)) {

        stmt.setString(1, loggedInUser);
        stmt.setString(2, gasType);
        stmt.setString(3, deliveryDate);
        stmt.setString(4, "Pending");
        stmt.setString(5, address);
        stmt.setDouble(6, price);

        int rowsInserted = stmt.executeUpdate();
        if (rowsInserted > 0) {
            JOptionPane.showMessageDialog(frame, "Gas Cylinder Booked!\nEstimated Delivery: " + deliveryDate + "\nPrice: ₹" + price, "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(frame, "Booking Failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(frame, "Database Error!", "Error", JOptionPane.ERROR_MESSAGE);
    }
}



    private JPanel createTrackingPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BorderLayout());

    statusLabel = new JLabel("Track your booking status here.");
    JButton btnRefresh = new JButton("Refresh Status");

    // Initialize table model with column names
    String[] columns = {"Booking ID", "Gas Type", "Delivery Date", "Days Left", "Status"};
    trackingTableModel = new DefaultTableModel(columns, 0);
    trackingTable = new JTable(trackingTableModel);

    // Scroll pane for table
    JScrollPane scrollPane = new JScrollPane(trackingTable);

    btnRefresh.addActionListener(e -> trackStatus());

    panel.add(statusLabel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    panel.add(btnRefresh, BorderLayout.SOUTH);

    return panel;
}

private void trackStatus() {
    if (loggedInUser == null) {
        JOptionPane.showMessageDialog(null, "Please log in first!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    

    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
        String query = "SELECT id, gas_type, delivery_date, status FROM bookings WHERE username = ?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, loggedInUser);

        ResultSet rs = stmt.executeQuery();
        trackingTableModel.setRowCount(0); // Clear previous data

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date currentDate = new Date();

        while (rs.next()) {
            int bookingId = rs.getInt("id");
            String gasType = rs.getString("gas_type");
            String deliveryDateStr = rs.getString("delivery_date");
            String status = rs.getString("status");

            // Convert delivery date string to Date
            Date deliveryDate = dateFormat.parse(deliveryDateStr);
            long diff = deliveryDate.getTime() - currentDate.getTime();
            int daysLeft = (int) (diff / (1000 * 60 * 60 * 24));

            // Update status based on remaining days
            if (daysLeft <= 0) {
                status = "Delivered";
            } else if (daysLeft == 1) {
                status = "Out for delivery";
            } else {
                status = "Processing";
            }

            trackingTableModel.addRow(new Object[]{bookingId, gasType, deliveryDateStr, daysLeft, status});
        }

    } catch (SQLException | ParseException ex) {
        ex.printStackTrace();
    }
}


   private JPanel createHistoryPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BorderLayout());

    // History Text Area
    historyArea = new JTextArea(15, 50);
    historyArea.setEditable(false);
    historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

    JScrollPane scrollPane = new JScrollPane(historyArea);

    // Date Filters
    JPanel filterPanel = new JPanel();
    filterPanel.setLayout(new FlowLayout());

    JLabel lblFrom = new JLabel("From:");
    JTextField txtFromDate = new JTextField(10);
    JLabel lblTo = new JLabel("To:");
    JTextField txtToDate = new JTextField(10);
    JButton btnFilter = new JButton("Filter");

    filterPanel.add(lblFrom);
    filterPanel.add(txtFromDate);
    filterPanel.add(lblTo);
    filterPanel.add(txtToDate);
    filterPanel.add(btnFilter);

    // Sorting Options
    String[] sortOptions = {"Latest First", "Oldest First"};
    JComboBox<String> sortDropdown = new JComboBox<>(sortOptions);
    filterPanel.add(new JLabel("Sort by:"));
    filterPanel.add(sortDropdown);

    // Load History Button
    JButton btnLoadHistory = new JButton("Load History");
    btnLoadHistory.addActionListener(e -> loadHistory(null, null, sortDropdown.getSelectedItem().toString()));

    // Filter Button Action
    btnFilter.addActionListener(e -> {
        String fromDate = txtFromDate.getText().trim();
        String toDate = txtToDate.getText().trim();
        loadHistory(fromDate, toDate, sortDropdown.getSelectedItem().toString());
    });

    panel.add(filterPanel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    panel.add(btnLoadHistory, BorderLayout.SOUTH);

    return panel;
}

private void loadHistory(String fromDate, String toDate, String sortOrder) {
    if (loggedInUser == null) {
        JOptionPane.showMessageDialog(frame, "Please log in first!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    historyArea.setText("Fetching booking history...\n");

    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/gas_booking", "root", "root")) {
        // Base Query
        String query = "SELECT id, gas_type, delivery_date, status, price FROM bookings WHERE username = ?";

        // Apply Date Filters (If delivery_date is DATE, else use STR_TO_DATE)
        boolean useDateFilter = fromDate != null && toDate != null && !fromDate.isEmpty() && !toDate.isEmpty();
        if (useDateFilter) {
            query += " AND delivery_date BETWEEN ? AND ?";
        }

        // Sorting (Using delivery_date)
        if (sortOrder.equals("Latest First")) {
            query += " ORDER BY delivery_date DESC";
        } else {
            query += " ORDER BY delivery_date ASC";
        }

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, loggedInUser);

        // If date filters are applied
        if (useDateFilter) {
            stmt.setString(2, fromDate);
            stmt.setString(3, toDate);
        }

        // Debugging SQL Query
        System.out.println("Executing query: " + query);
        System.out.println("Username: " + loggedInUser);
        if (useDateFilter) {
            System.out.println("From Date: " + fromDate + ", To Date: " + toDate);
        }

        ResultSet rs = stmt.executeQuery();

        if (!rs.isBeforeFirst()) {
            historyArea.setText("No past bookings found for the selected period.");
            return;
        }

        // Formatting Header
        historyArea.setText("Your Booking History:\n");
        historyArea.append("--------------------------------------------------------------\n");
        historyArea.append(String.format("%-10s %-15s %-15s %-15s\n", "ID", "Gas Type", "Delivery Date", "Status"));
        historyArea.append("--------------------------------------------------------------\n");

        int totalBookings = 0;
        int deliveredCount = 0;

        while (rs.next()) {
            int id = rs.getInt("id");
            String gasType = rs.getString("gas_type");
            String deliveryDate = rs.getString("delivery_date");
            String status = rs.getString("status");

            if (status.equalsIgnoreCase("Delivered")) {
                deliveredCount++;
            }

            historyArea.append(String.format("%-10d %-15s %-15s %-15s\n", id, gasType, deliveryDate, status));
            totalBookings++;
        }

        historyArea.append("\n--------------------------------------------------------------\n");
        historyArea.append("Total Bookings: " + totalBookings + " | Delivered: " + deliveredCount);
        historyArea.append("\n--------------------------------------------------------------\n");

    } catch (SQLException ex) {
        ex.printStackTrace(); // Print detailed SQL error
        historyArea.setText("Error fetching history: " + ex.getMessage());
    }
}


    private JPanel createInvoicePanel() {
    JPanel panel = new JPanel(new BorderLayout());

    invoiceArea = new JTextArea(15, 40);
    invoiceArea.setEditable(false);
    invoiceArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

    JButton btnGenerateInvoice = new JButton("Generate Invoice");
    JButton btnPrintInvoice = new JButton("Print Invoice");

    btnGenerateInvoice.addActionListener(e -> generateInvoice());
    btnPrintInvoice.addActionListener(e -> printInvoice());

    JPanel buttonPanel = new JPanel();
    buttonPanel.add(btnGenerateInvoice);
    buttonPanel.add(btnPrintInvoice);

    panel.add(new JScrollPane(invoiceArea), BorderLayout.CENTER);
    panel.add(buttonPanel, BorderLayout.SOUTH);

    return panel;
}

private void generateInvoice() {
    if (loggedInUser == null) {
        JOptionPane.showMessageDialog(frame, "Please log in first!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    invoiceArea.setText("Generating Invoice...\n");

    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
        // Fetch the latest booking for the logged-in user
        String query = "SELECT id, gas_type, delivery_date, status, address, price FROM bookings WHERE username = ? ORDER BY id DESC LIMIT 1";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, loggedInUser);
        
        ResultSet rs = stmt.executeQuery();

        if (!rs.next()) {
            invoiceArea.setText("No booking found to generate an invoice.");
            return;
        }

        // Fetch Data
        int id = rs.getInt("id");
        String gasType = rs.getString("gas_type");
        String deliveryDate = rs.getString("delivery_date");
        String status = rs.getString("status");
        String address = rs.getString("address");
        double price = rs.getDouble("price");

        // Calculate total cost (example: adding 5% tax and delivery fee)
        double tax = price * 0.05;
        double deliveryFee = 50.00;
        double totalCost = price + tax + deliveryFee;

        // Format invoice
        invoiceArea.setText("--------------------------------------------------\n");
        invoiceArea.append("                GAS BOOKING INVOICE               \n");
        invoiceArea.append("--------------------------------------------------\n");
        invoiceArea.append(String.format("Invoice ID: %d\n", id));
        invoiceArea.append(String.format("Customer: %s\n", loggedInUser));
        invoiceArea.append(String.format("Gas Type: %s\n", gasType));
        invoiceArea.append(String.format("Delivery Date: %s\n", deliveryDate));
        invoiceArea.append(String.format("Status: %s\n", status));
        invoiceArea.append(String.format("Address: %s\n", address));
        invoiceArea.append("--------------------------------------------------\n");
        invoiceArea.append(String.format("Gas Price: ₹%.2f\n", price));
        invoiceArea.append(String.format("Tax (5%%): ₹%.2f\n", tax));
        invoiceArea.append(String.format("Delivery Fee: ₹%.2f\n", deliveryFee));
        invoiceArea.append("--------------------------------------------------\n");
        invoiceArea.append(String.format("Total Amount: ₹%.2f\n", totalCost));
        invoiceArea.append("--------------------------------------------------\n");
        invoiceArea.append("          Thank you for choosing our service!     \n");
        invoiceArea.append("--------------------------------------------------\n");

    } catch (SQLException ex) {
        ex.printStackTrace();
        invoiceArea.setText("Error generating invoice: " + ex.getMessage());
    }
}

private void printInvoice() {
    SwingUtilities.invokeLater(() -> {
        try {
            boolean printed = invoiceArea.print(); // Printing JTextArea content
            if (printed) {
                JOptionPane.showMessageDialog(frame, "Invoice printed successfully!", "Print Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(frame, "Print canceled!", "Print Failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(frame, "Printing error: " + e.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace(); // Print the error for debugging
        }
    });
}



    private void enableTabs(boolean enable) {
    // Start from index 2 because Login/Register should always be enabled
    for (int i = 2; i < tabbedPane.getTabCount(); i++) {
        tabbedPane.setEnabledAt(i, enable);
    }
}

    public static void main(String[] args) {
        new GasBookingSystem();
    }
}
