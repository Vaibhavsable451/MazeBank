package com.example.mazebank.Controllers;

import com.example.mazebank.Models.Model;
import com.example.mazebank.Views.AccountType;
import javafx.collections.FXCollections;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {
    public ChoiceBox<AccountType> acc_selector;
    public Label payee_address_lbl;
    public TextField payee_address_fld;
    public TextField password_fld;
    public Button login_btn;
    public Label error_lbl;
    
    private void showLoginError() {
        payee_address_fld.setText("");
        password_fld.setText("");
        error_lbl.setText("Invalid login credentials");
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        acc_selector.setItems(FXCollections.observableArrayList(AccountType.CLIENT,AccountType.ADMIN));
        acc_selector.setValue(Model.getInstance().getViewFactory().getLoginAccountType());
        acc_selector.valueProperty().addListener(observable -> Model.getInstance().getViewFactory().setLoginAccountType(acc_selector.getValue()));
        login_btn.setOnAction(actionEvent -> onLogin());

    }
    
    private void onLogin() {
        System.out.println("\n=== Starting Login Process ===");
        Stage stage = (Stage) login_btn.getScene().getWindow();
        String username = payee_address_fld.getText().trim();
        String password = password_fld.getText();
        
        System.out.println("Login attempt - Username: '" + username + "', Password length: " + password.length());
        System.out.println("Account type: " + Model.getInstance().getViewFactory().getLoginAccountType());

        if (username.isEmpty() || password.isEmpty()) {
            String errorMsg = "Please enter both username and password";
            System.out.println(errorMsg);
            error_lbl.setText(errorMsg);
            return;
        }

        if (Model.getInstance().getViewFactory().getLoginAccountType() == AccountType.CLIENT) {
            System.out.println("Processing client login...");
            Model.getInstance().evaluateClientCred(username, password);
            if (Model.getInstance().isClientLoginSuccessFlag()) {
                System.out.println("Client login successful, showing dashboard...");
                Model.getInstance().getViewFactory().showClientDashboard();
                Model.getInstance().getViewFactory().closeStage(stage);
            } else {
                System.out.println("Client login failed");
                showLoginError();
            }
        } else {
            System.out.println("Processing admin login...");
            // TODO: Implement admin login validation
            System.out.println("Admin login bypassed (not yet implemented)");
            Model.getInstance().getViewFactory().showAdminWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
        }

    }

}
