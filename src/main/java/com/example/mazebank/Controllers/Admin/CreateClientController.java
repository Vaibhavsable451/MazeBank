package com.example.mazebank.Controllers.Admin;

import com.example.mazebank.Models.Model;
import java.sql.SQLException;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.Random;
import java.util.ResourceBundle;

public class CreateClientController implements Initializable {
    public TextField fName_fid;
    public TextField LName_fid;
    public TextField password_fId;
    public CheckBox pAddress_box;
    public Label pAddress_lbl;
    public CheckBox ch_acc_box;
    public TextField ch_amount_fid;
    public CheckBox sv_acc_box;
    public TextField sv_amount_fid;
    public Button create_client_btn;
    public Label error_lbl;

    private String payeeAddress;
    private final Random random = new Random();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupListeners();
        generatePayeeAddress();
        pAddress_box.setSelected(true);
        ch_acc_box.setSelected(true);
        sv_acc_box.setSelected(true);
    }

    private void setupListeners() {
        // Generate new payee address when the checkbox is toggled
        pAddress_box.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                generatePayeeAddress();
            } else {
                pAddress_lbl.setText("");
            }
        });

        // Set default amount when checking account is selected
        ch_acc_box.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                ch_amount_fid.setText("0.0");
            } else {
                ch_amount_fid.setText("");
            }
        });

        // Set default amount when savings account is selected
        sv_acc_box.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                sv_amount_fid.setText("0.0");
            } else {
                sv_amount_fid.setText("");
            }
        });

        // Create client button action
        create_client_btn.setOnAction(event -> createClient());
    }

    private void generatePayeeAddress() {
        if (pAddress_box.isSelected()) {
            payeeAddress = "user_" + (10000 + random.nextInt(90000));
            pAddress_lbl.setText(payeeAddress);
            pAddress_lbl.setTextFill(Color.BLACK);
        }
    }

    private void createClient() {
        // Validate inputs
        if (!validateInputs()) {
            return;
        }

        // Get input values
        String firstName = fName_fid.getText().trim();
        String lastName = LName_fid.getText().trim();
        String password = password_fId.getText();

        // Create client
        boolean success = Model.getInstance().createClient(firstName, lastName, payeeAddress, password);
        
        if (success) {
            // Handle account creation and deposits if needed
            handleAccountCreation(firstName, lastName, payeeAddress, password);
            showSuccess("Client created successfully!");
            clearForm();
            
            // Show success alert
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText("Client created successfully!");
            alert.showAndWait();
        } else {
            showError("Failed to create client. The payee address might already be in use.");
        }
    }

    private boolean validateInputs() {
        // Check required fields
        if (fName_fid.getText().trim().isEmpty() || 
            LName_fid.getText().trim().isEmpty() || 
            password_fId.getText().isEmpty()) {
            showError("Please fill in all required fields.");
            return false;
        }

        // Check if at least one account type is selected
        if (!ch_acc_box.isSelected() && !sv_acc_box.isSelected()) {
            showError("Please select at least one account type.");
            return false;
        }

        // Validate amounts
        try {
            if (ch_acc_box.isSelected()) {
                double amount = Double.parseDouble(ch_amount_fid.getText());
                if (amount < 0) {
                    showError("Amount cannot be negative.");
                    return false;
                }
            }
            if (sv_acc_box.isSelected()) {
                double amount = Double.parseDouble(sv_amount_fid.getText());
                if (amount < 0) {
                    showError("Amount cannot be negative.");
                    return false;
                }
            }
        } catch (NumberFormatException e) {
            showError("Please enter valid amounts.");
            return false;
        }

        return true;
    }

    private void handleAccountCreation(String firstName, String lastName, String payeeAddress, String password) {
        try {
            // Get the client ID for the newly created client
            int clientId = Model.getInstance().getDatabaseDriver().getClientIdByPayeeAddress(payeeAddress);
            
            if (clientId > 0) {
                // Get the client's accounts
                var accounts = Model.getInstance().getDatabaseDriver().searchClientAccounts(payeeAddress);
                
                // Process checking account deposit if selected
                if (ch_acc_box.isSelected()) {
                    double amount = Double.parseDouble(ch_amount_fid.getText());
                    if (amount > 0) {
                        // Find the checking account
                        while (accounts.next()) {
                            if (accounts.getString("AccountType").equals("CHECKING")) {
                                String accountNumber = accounts.getString("AccountNumber");
                                Model.getInstance().deposit(accountNumber, amount);
                                break;
                            }
                        }
                        accounts.beforeFirst(); // Reset the result set
                    }
                }
                
                // Process savings account deposit if selected
                if (sv_acc_box.isSelected()) {
                    double amount = Double.parseDouble(sv_amount_fid.getText());
                    if (amount > 0) {
                        // Find the savings account
                        while (accounts.next()) {
                            if (accounts.getString("AccountType").equals("SAVINGS")) {
                                String accountNumber = accounts.getString("AccountNumber");
                                Model.getInstance().deposit(accountNumber, amount);
                                break;
                            }
                        }
                    }
                }
                accounts.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Error processing initial deposits: " + e.getMessage());
        } catch (NumberFormatException e) {
            e.printStackTrace();
            showError("Invalid amount format for initial deposit");
        }
    }
    

    private void clearForm() {
        fName_fid.clear();
        LName_fid.clear();
        password_fId.clear();
        generatePayeeAddress();
        ch_acc_box.setSelected(true);
        sv_acc_box.setSelected(true);
        ch_amount_fid.setText("0.0");
        sv_amount_fid.setText("0.0");
        error_lbl.setText("");
    }

    private void showError(String message) {
        error_lbl.setText(message);
        error_lbl.setTextFill(Color.RED);
    }

    private void showSuccess(String message) {
        error_lbl.setText(message);
        error_lbl.setTextFill(Color.GREEN);
    }
}
