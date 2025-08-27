package com.example.mazebank.Controllers.Admin;

import com.example.mazebank.Models.Model;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DepositController implements Initializable {
    public TextField pAddress_fld;
    public ListView<String> result_listview;
    public Button search_btn;
    public TextField amount_fld;
    public Button deposit_btn;
    public Label message_lbl;
    public TextField account_number_fld;

    private ObservableList<String> accountList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        accountList = FXCollections.observableArrayList();
        result_listview.setItems(accountList);
        
        // Set up button actions
        search_btn.setOnAction(event -> searchClientAccounts());
        deposit_btn.setOnAction(event -> processDeposit());
        
        // Add listener to account selection
        result_listview.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    account_number_fld.setText(extractAccountNumber(newValue));
                }
            });
    }

    private void searchClientAccounts() {
        String payeeAddress = pAddress_fld.getText().trim();
        if (payeeAddress.isEmpty()) {
            showMessage("Please enter a payee address.", Color.RED);
            return;
        }

        accountList.clear();
        try {
            ResultSet rs = Model.getInstance().getDatabaseDriver().searchClientAccounts(payeeAddress);
            if (rs != null) {
                boolean hasAccounts = false;
                while (rs.next()) {
                    String accountType = rs.getString("AccountType");
                    String accountNumber = rs.getString("AccountNumber");
                    double balance = rs.getDouble("Balance");
                    accountList.add(String.format("%s - %s - ₹%.2f", 
                        accountType, accountNumber, balance));
                    hasAccounts = true;
                }
                if (!hasAccounts) {
                    showMessage("No accounts found for this payee address.", Color.RED);
                }
            } else {
                showMessage("No client found with this payee address.", Color.RED);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Error searching for accounts.", Color.RED);
        }
    }

    private void processDeposit() {
        String accountNumber = account_number_fld.getText().trim();
        String amountText = amount_fld.getText().trim();
        String payeeAddress = pAddress_fld.getText().trim();
        
        // Validate inputs
        if (payeeAddress.isEmpty()) {
            showMessage("Please search for a client first.", Color.RED);
            return;
        }
        
        if (accountNumber.isEmpty()) {
            showMessage("Please select an account.", Color.RED);
            return;
        }
        
        if (amountText.isEmpty()) {
            showMessage("Please enter an amount.", Color.RED);
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                showMessage("Amount must be greater than zero.", Color.RED);
                return;
            }
            
            // Process deposit
            boolean success = Model.getInstance().deposit(accountNumber, amount);
            if (success) {
                showMessage(String.format("Successfully deposited ₹%,.2f to account %s", amount, accountNumber), Color.GREEN);
                // Refresh the account list
                searchClientAccounts();
                // Clear the amount field
                amount_fld.clear();
                // Clear the selected account
                account_number_fld.clear();
            } else {
                showMessage("Deposit failed. The account may not exist or there was a database error.", Color.RED);
            }
        } catch (NumberFormatException e) {
            showMessage("Please enter a valid numeric amount.", Color.RED);
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("An error occurred: " + e.getMessage(), Color.RED);
        }
    }
    
    private String extractAccountNumber(String accountInfo) {
        // Extract account number from the list view item
        // Format: "CHECKING - CHK123456789 - ₹100.00"
        try {
            String[] parts = accountInfo.split(" - ");
            if (parts.length > 1) {
                return parts[1].trim();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
    
    private void showMessage(String message, Color color) {
        message_lbl.setText(message);
        message_lbl.setTextFill(color);
    }
}
