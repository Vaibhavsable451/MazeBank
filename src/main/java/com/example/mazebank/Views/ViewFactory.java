package com.example.mazebank.Views;

import com.example.mazebank.Controllers.Admin.AdminController;
import com.example.mazebank.Controllers.Client.ClientController;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import javafx.beans.property.StringProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ViewFactory {
    public Node getClientView;
    private AccountType loginAccountType;
    private static final Logger logger = LoggerFactory.getLogger(ViewFactory.class);
    private final ObjectProperty<ClientMenuOptions> clientSelectedMenuItem;
    //client views
    private AnchorPane dashboardView;
    private ClientController clientController;
    private AnchorPane transactionsView;
    private AnchorPane accountsView;

    //Admin Views
    private final ObjectProperty<AdminMenuOptions> adminSelectedMenuItem;
    private AnchorPane createClientView;
    private AnchorPane clientView;
    private AnchorPane depositView;


    public ViewFactory(StringProperty clientSelectedMenuItem) {
        this.loginAccountType = AccountType.CLIENT;
        this.clientSelectedMenuItem = new SimpleObjectProperty<>();
        this.adminSelectedMenuItem = new SimpleObjectProperty<>();
    }
    public AccountType getLoginAccountType(){
        return loginAccountType;
    }

    public void setLoginAccountType(AccountType loginAccountType) {
        this.loginAccountType = loginAccountType;
    }

    public ObjectProperty<ClientMenuOptions> getClientSelectedMenuItem(){
        return  clientSelectedMenuItem;
    }
    
    public void showClientDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Client/Client.fxml"));
            clientController = new ClientController();
            loader.setController(clientController);
            createStage(loader);
        } catch (Exception e) {
            logger.error("Failed to show client dashboard: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to initialize client dashboard", e);
        }
    }


        public AnchorPane getDashboardView() {
        if (dashboardView == null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Client/Dashboard.fxml"));
                dashboardView = loader.load();
                // Add listener to clientSelectedMenuItem if needed
                clientSelectedMenuItem.addListener((observableValue, oldValue, newValue) -> {
                    // Handle menu item selection changes here
                    if (newValue != null) {
                        logger.debug("Selected menu item changed to: {}", newValue);
                    }
                });
            } catch (Exception e) {
                logger.error("Failed to load dashboard view: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to load dashboard view", e);
            }
        }
        return dashboardView;
    }

    public AnchorPane getTransactionsView() {
        if (transactionsView == null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Client/Transaction.fxml"));
                transactionsView = loader.load();
                // Add any necessary initialization for transactions view here
            } catch (Exception e) {
                logger.error("Failed to load transactions view: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to load transactions view", e);
            }
        }
        return transactionsView;
    }

    public AnchorPane getAccountsView() {
        if(accountsView == null){
            try{
                accountsView = new FXMLLoader(getClass().getResource("/Fxml/Client/Accounts.fxml")).load();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        return  accountsView;
    }



        /**
         * @deprecated This method is not being used and may be removed in future versions.
         * Use alternative navigation methods instead.
         */
        @Deprecated(since = "1.0", forRemoval = true)
        public void showClientWindow() {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Client/Client.fxml"));
                ClientController clientController = new ClientController();
                loader.setController(clientController);
                createStage(loader);
            } catch (Exception e) {
                logger.error("Failed to show client window: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to initialize client window", e);
            }
        }
        public AnchorPane getCreateClientView(){
            if(createClientView == null){
                try{
                    createClientView = new FXMLLoader(getClass().getResource("/Fxml/Admin/CreateClient.fxml")).load();

                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            return createClientView;
        }

        //Admin Views Section //

    public ObjectProperty<AdminMenuOptions> getAdminSelectedMenuItem(){
            return  adminSelectedMenuItem;
    }
    public AnchorPane getClientView(){
            if(clientView == null){
                try{
                    clientView = new FXMLLoader(getClass().getResource("/Fxml/Admin/Clients.fxml")).load();
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            return clientView;
    }
    public AnchorPane getDepositView(){
            if (depositView == null){
                try{
                    depositView = new FXMLLoader(getClass().getResource("/Fxml/Admin/Deposit.fxml")).load();
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            return  depositView;
    }
        public void showAdminWindow(){
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Admin/Admin.fxml"));
            AdminController controller = new AdminController();
            loader.setController(controller);
            createStage(loader);
        }
    public void showLoginWindow () {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login.fxml"));
        createStage(loader);
    }
        private void createStage (FXMLLoader loader){
            Scene scene = null;
            try {
                scene = new Scene(loader.load());
            } catch (Exception e) {
                logger.error("Failed to create stage: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to initialize application stage", e);
            }
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.getIcons().add(new Image(String.valueOf(getClass().getResource("/Images/icon.jpg"))));
            stage.setResizable(false);
            stage.setTitle("Maze Bank");
            stage.show();
        }



    public void closeStage(Stage stage) {
            if (stage != null) {
                stage.close();
            }
        }
    }

