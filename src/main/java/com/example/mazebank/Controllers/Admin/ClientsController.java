package com.example.mazebank.Controllers.Admin;

import com.example.mazebank.Models.Model;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import javafx.scene.control.cell.TextFieldListCell;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class ClientsController implements Initializable {
    public ListView<String> clients_listview;
    private ObservableList<String> clientsList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        clientsList = FXCollections.observableArrayList();
        clients_listview.setItems(clientsList);
        loadAllClients();
    }

    private void loadAllClients() {
        clientsList.clear();
        try {
            ResultSet rs = Model.getInstance().getDatabaseDriver().getAllClients();
            if (rs != null) {
                while (rs.next()) {
                    String clientInfo = String.format("ID: %d | Name: %s %s | Payee: %s | Created: %s",
                            rs.getInt("ID"),
                            rs.getString("FirstName"),
                            rs.getString("LastName"),
                            rs.getString("PayeeAddress"),
                            rs.getString("Date"));
                    clientsList.add(clientInfo);
                }
            } else {
                clientsList.add("No clients found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            clientsList.add("Error loading clients");
        }
    }
}
