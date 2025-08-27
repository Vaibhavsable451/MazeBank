package com.example.mazebank.Models;

import com.example.mazebank.Views.AccountType;
import com.example.mazebank.Views.ViewFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class Model {
    private static Model model;
    private final ViewFactory viewFactory;
    private final DatabaseDriver databaseDriver = new DatabaseDriver();
    private AccountType loginAccountType = AccountType.CLIENT;
    private final Client client;
    private boolean clientLoginSuccessFlag;

    private Model() {
        StringProperty clientSelectedMenuItem = new SimpleStringProperty("");
        this.viewFactory = new ViewFactory(clientSelectedMenuItem);
        this.clientLoginSuccessFlag = false;
        this.client = new Client("", "", "", null, null, null);
    }

    public static synchronized Model getInstance() {
        if (model == null) {
            model = new Model();
        }
        return model;
    }

    public ViewFactory getViewFactory() {
        return viewFactory;
    }

    public DatabaseDriver getDatabaseDriver() {
        return databaseDriver;
    }

    public AccountType getLoginAccountType() {
        return loginAccountType;
    }

    public void setLoginAccountType(AccountType loginAccountType) {
        this.loginAccountType = loginAccountType;
    }

    public boolean isClientLoginSuccessFlag() {
        return clientLoginSuccessFlag;
    }

    public void setClientLoginSuccessFlag(boolean flag) {
        this.clientLoginSuccessFlag = flag;
    }

    public Client getClient() {
        return client;
    }

    public boolean createClient(String fName, String lName, String pAddress, String password) {
        return databaseDriver.createClient(fName, lName, pAddress, password);
    }

    public boolean deposit(String accountNumber, double amount) {
        return databaseDriver.deposit(accountNumber, amount);
    }

    public void listAllClients() {
        databaseDriver.listAllClients();
    }

    public void evaluateClientCred(String pAddress, String password) {
        System.out.println("\n=== Starting Client Credential Evaluation ===");
        System.out.println("Attempting login with PayeeAddress: " + pAddress);
        
        // List all clients for debugging
        listAllClients();
        
        // Get client by PayeeAddress only
        ResultSet resultSet = null;
        try {
            System.out.println("Fetching client data from database...");
            resultSet = databaseDriver.getClientData(pAddress, password);
            
            if (resultSet != null) {
                System.out.println("ResultSet is not null, checking for data...");
                if (resultSet.next()) {
                    String dbPayeeAddress = resultSet.getString("PayeeAddress");
                    String dbPassword = resultSet.getString("Password");
                    String dbFirstName = resultSet.getString("FirstName");
                    String dbLastName = resultSet.getString("LastName");
                    
                    System.out.println("\n=== Database Record Found ===");
                    System.out.println("PayeeAddress from DB: '" + dbPayeeAddress + "'");
                    System.out.println("First Name: " + dbFirstName);
                    System.out.println("Last Name: " + dbLastName);
                    System.out.println("Password Length: " + (dbPassword != null ? dbPassword.length() : "null"));
                    System.out.println("Input Password Length: " + password.length());
                    
                    // Debug password comparison
                    boolean passwordsMatch = password.equals(dbPassword);
                    System.out.println("Passwords match: " + passwordsMatch);
                    
                    // Verify password matches
                    if (passwordsMatch) {
                        this.client.firstNameProperty().set(dbFirstName);
                        this.client.lastNameProperty().set(dbLastName);
                        this.client.pAddressProperty().set(dbPayeeAddress);
                        
                        try {
                            String dateStr = resultSet.getString("Date");
                            System.out.println("Date string from DB: " + dateStr);
                            String[] dateParts = dateStr.split("-");
                            if (dateParts.length >= 3) {
                                LocalDate date = LocalDate.of(
                                    Integer.parseInt(dateParts[0]),
                                    Integer.parseInt(dateParts[1]),
                                    Integer.parseInt(dateParts[2])
                                );
                                this.client.dateProperty().set(date);
                            } else {
                                System.err.println("Invalid date format in database: " + dateStr);
                            }
                        } catch (Exception e) {
                            System.err.println("Error parsing date: " + e.getMessage());
                            e.printStackTrace();
                        }
                        
                        this.clientLoginSuccessFlag = true;
                        System.out.println("Login successful for: " + pAddress);
                    } else {
                        System.out.println("Invalid password for user: " + pAddress);
                        this.clientLoginSuccessFlag = false;
                    }
                } else {
                    System.out.println("No user found with PayeeAddress: " + pAddress);
                    this.clientLoginSuccessFlag = false;
                }
            } else {
                System.out.println("Database query returned null result set");
                this.clientLoginSuccessFlag = false;
            }
        } catch (SQLException e) {
            System.err.println("SQL Exception during login: " + e.getMessage());
            e.printStackTrace();
            this.clientLoginSuccessFlag = false;
        } finally {
            try {
                if (resultSet != null) {
                    resultSet.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
