package com.example.mazebank.Models;

import java.sql.*;
import java.time.LocalDate;

public class DatabaseDriver {

    private Connection conn;
    private static final String DB_URL = "jdbc:sqlite:mazebank.db";

    public DatabaseDriver(){
        try {
            this.conn = DriverManager.getConnection(DB_URL);
            createTablesIfNotExist();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createTablesIfNotExist() {
        try (Statement stmt = conn.createStatement()) {
            // Create Clients table if not exists
            stmt.execute("CREATE TABLE IF NOT EXISTS Clients (" +
                    "ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "FirstName VARCHAR(50) NOT NULL, " +
                    "LastName VARCHAR(50) NOT NULL, " +
                    "PayeeAddress VARCHAR(100) UNIQUE NOT NULL, " +
                    "Password VARCHAR(100) NOT NULL, " +
                    "Date DATE NOT NULL)");

            // Create Accounts table if not exists
            stmt.execute("CREATE TABLE IF NOT EXISTS Accounts (" +
                    "ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "OwnerID INTEGER NOT NULL, " +
                    "AccountNumber VARCHAR(20) UNIQUE NOT NULL, " +
                    "Balance DECIMAL(10,2) NOT NULL, " +
                    "AccountType VARCHAR(10) NOT NULL, " +
                    "DateCreated DATE NOT NULL, " +
                    "FOREIGN KEY (OwnerID) REFERENCES Clients(ID))");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ResultSet getClientData(String pAddress, String password) {
        System.out.println("Executing query for PayeeAddress: " + pAddress);
        try {
            // Use forward-only cursor for SQLite compatibility
            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT * FROM Clients WHERE PayeeAddress = ?");
            pstmt.setString(1, pAddress);
            System.out.println("SQL Query: " + pstmt.toString());
            ResultSet rs = pstmt.executeQuery();
            
            // Check if we have results by trying to move to first row
            if (!rs.next()) {
                System.out.println("No user found with PayeeAddress: " + pAddress);
                // Return a new empty result set
                return pstmt.getResultSet();
            } else {
                // We have a result, log the details
                String dbPayeeAddress = rs.getString("PayeeAddress");
                System.out.println("Found user with PayeeAddress: " + dbPayeeAddress);
                System.out.println("Database PayeeAddress: '" + dbPayeeAddress + "'");
                System.out.println("Input PayeeAddress:    '" + pAddress + "'");
                System.out.println("Addresses match: " + pAddress.equals(dbPayeeAddress));
                
                // Return a new result set that the caller can iterate over
                pstmt = conn.prepareStatement(
                    "SELECT * FROM Clients WHERE PayeeAddress = ?");
                pstmt.setString(1, pAddress);
                return pstmt.executeQuery();
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in getClientData: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public boolean createClient(String fName, String lName, String pAddress, String password) {
        String sql = "INSERT INTO Clients(FirstName, LastName, PayeeAddress, Password, Date) VALUES(?,?,?,?,?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, fName);
            pstmt.setString(2, lName);
            pstmt.setString(3, pAddress);
            pstmt.setString(4, password);
            pstmt.setString(5, LocalDate.now().toString());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                return false;
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int clientId = generatedKeys.getInt(1);
                    return createAccount(clientId, "CHECKING", 0.0) && 
                           createAccount(clientId, "SAVINGS", 0.0);
                }
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean createAccount(int ownerId, String accountType, double initialBalance) {
        String sql = "INSERT INTO Accounts(OwnerID, AccountNumber, Balance, AccountType, DateCreated) VALUES(?,?,?,?,?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ownerId);
            pstmt.setString(2, generateAccountNumber(accountType));
            pstmt.setDouble(3, initialBalance);
            pstmt.setString(4, accountType);
            pstmt.setString(5, LocalDate.now().toString());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String generateAccountNumber(String accountType) {
        String prefix = accountType.equals("CHECKING") ? "CHK" : "SAV";
        return prefix + System.currentTimeMillis();
    }

    public boolean deposit(String accountNumber, double amount) {
        if (amount <= 0) {
            System.err.println("Deposit amount must be greater than zero");
            return false;
        }
        
        String sql = "UPDATE Accounts SET Balance = Balance + ? WHERE AccountNumber = ?";
        boolean autoCommit = true;
        try {
            // Save current auto-commit mode
            autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            
            // First verify the account exists
            String checkSql = "SELECT Balance FROM Accounts WHERE AccountNumber = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, accountNumber);
                ResultSet rs = checkStmt.executeQuery();
                if (!rs.next()) {
                    System.err.println("Account not found: " + accountNumber);
                    return false;
                }
                double currentBalance = rs.getDouble("Balance");
                System.out.println(String.format("Current balance: %.2f, Depositing: %.2f", currentBalance, amount));
            }
            
            // Perform the deposit
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDouble(1, amount);
                pstmt.setString(2, accountNumber);
                int rowsUpdated = pstmt.executeUpdate();
                
                if (rowsUpdated > 0) {
                    // Verify the update
                    try (PreparedStatement verifyStmt = conn.prepareStatement(
                            "SELECT Balance FROM Accounts WHERE AccountNumber = ?")) {
                        verifyStmt.setString(1, accountNumber);
                        ResultSet rs = verifyStmt.executeQuery();
                        if (rs.next()) {
                            System.out.println("New balance: " + rs.getDouble("Balance"));
                        }
                    }
                    conn.commit();
                    return true;
                }
                return false;
            }
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back transaction: " + ex.getMessage());
            }
            System.err.println("Error in deposit: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                conn.setAutoCommit(autoCommit);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }
    
    public int getClientIdByPayeeAddress(String payeeAddress) throws SQLException {
        String sql = "SELECT ID FROM Clients WHERE PayeeAddress = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, payeeAddress);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getInt("ID") : -1;
        }
    }
    
    public String getAccountNumber(int clientId, String accountType) throws SQLException {
        String sql = "SELECT AccountNumber FROM Accounts WHERE OwnerID = ? AND AccountType = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, clientId);
            pstmt.setString(2, accountType);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getString("AccountNumber") : null;
        }
    }
    
    public void listAllClients() {
        String sql = "SELECT ID, FirstName, LastName, PayeeAddress, Password, Date FROM Clients";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            System.out.println("\n=== All Clients in Database ===");
            while (rs.next()) {
                System.out.println(String.format(
                    "ID: %d, Name: %s %s, PayeeAddress: %s, Password: %s, Date: %s",
                    rs.getInt("ID"),
                    rs.getString("FirstName"),
                    rs.getString("LastName"),
                    rs.getString("PayeeAddress"),
                    rs.getString("Password"),
                    rs.getString("Date")
                ));
            }
            System.out.println("=== End of Client List ===\n");
        } catch (SQLException e) {
            System.err.println("Error listing clients: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public ResultSet searchClientAccounts(String payeeAddress) {
        String sql = "SELECT a.* FROM Accounts a " +
                    "JOIN Clients c ON a.OwnerID = c.ID " +
                    "WHERE c.PayeeAddress = ? " +
                    "ORDER BY a.AccountType";
            
        try {
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, payeeAddress);
            return pstmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public ResultSet getAllClients() {
        String sql = "SELECT * FROM Clients ORDER BY ID";
        try {
            Statement stmt = conn.createStatement();
            return stmt.executeQuery(sql);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
