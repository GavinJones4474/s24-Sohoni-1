package WordleGame;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.util.Objects;

public class LoginPage {
    private GameDriver m_GameDriver;
    @FXML
    private Label instructionLabel;
    @FXML
    private TextField passwordBox;
    @FXML
    private TextField usernameBox;
    @FXML
    private Button loginButton;
    @FXML
    private Button createAccountButton;
    @FXML
    private Label badValueLabel;
    @FXML
    private Label swapInstructionsLabel;
    @FXML
    private Button swapToCreateAccountButton;
    @FXML
    private Button swapToLoginButton;
    private Stage stage;
    private boolean creatingAccount = false;
    private boolean userSet = false;

    public void setM_GameDriver(GameDriver m_GameDriver) {
        this.m_GameDriver = m_GameDriver;
    }

    public void setStage(Stage stage) {
        this.stage=stage;
        stage.addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, this::closeWindowEvent);
    }

    @FXML
    public void SwapLoginAccountCreation() {
        if (creatingAccount) {
            creatingAccount = false;
            swapToLoginButton.setVisible(false);
            swapToCreateAccountButton.setVisible(true);
            loginButton.setVisible(true);
            createAccountButton.setVisible(false);
            instructionLabel.setText("Log in to Account");
            swapInstructionsLabel.setText("Don't already have an account?");
            badValueLabel.setVisible(false);
        } else {
            creatingAccount = true;
            swapToLoginButton.setVisible(true);
            swapToCreateAccountButton.setVisible(false);
            loginButton.setVisible(false);
            createAccountButton.setVisible(true);
            instructionLabel.setText("Create New Account");
            swapInstructionsLabel.setText("Already have an account?");
            badValueLabel.setVisible(false);
        }
    }

    @FXML
    public void ConfirmPossibleAccountInfo() {
        badValueLabel.setVisible(false);
        if (!Objects.equals(usernameBox.getText(), "") && !Objects.equals(passwordBox.getText(), "")){
            loginButton.setDisable(false);
            createAccountButton.setDisable(false);
        } else {
            loginButton.setDisable(true);
            createAccountButton.setDisable(true);
        }
    }

    @FXML
    public void LogInToAccount() {
        if (m_GameDriver.loginUser(usernameBox.getText(), passwordBox.getText())){
            userSet = true;
            stage.close();
        } else {
            badValueLabel.setText("Incorrect Username or Password");
            badValueLabel.setVisible(true);
        }
    }

    @FXML
    public void CreateNewAccount() {
        if (m_GameDriver.createUser("user", usernameBox.getText(), passwordBox.getText())){
            userSet = true;
            stage.close();
        } else {
            badValueLabel.setText("Cannot create an account with this username/password");
            badValueLabel.setVisible(true);
        }
    }

    @FXML
    public void PlayAsGuest() {
        m_GameDriver.playAsGuest();
        userSet = true;
        stage.close();
    }

    private void closeWindowEvent(WindowEvent e){
        if (!userSet) PlayAsGuest();
    }
}
