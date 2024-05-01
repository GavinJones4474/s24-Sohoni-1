package WordleGame;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.FileNotFoundException;
import java.util.Objects;

/**
 * Provides an interface for the user to log in before the game begins
 */
public class LoginPage {
    private GameDriver m_GameDriver;
    private Stage stage;
    private boolean creatingAccount = false;
    private boolean userSet = false;
    @FXML
    private Label instructionLabel;
    @FXML
    private PasswordField passwordBox;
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

    /**
     * Adds a pointer to the GameDriver so the account information can be transferred
     * @param m_GameDriver the GameDriver connected to this game's Controller
     */
    public void setM_GameDriver(GameDriver m_GameDriver) {
        this.m_GameDriver = m_GameDriver;
    }

    /**
     * Enables the LoginPage to close itself upon a successful login attempt
     * @param stage the stage that the LoginPage is connected to
     */
    public void setStage(Stage stage) {
        this.stage=stage;
        stage.addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, this::closeWindowEvent);
    }

    /**
     * Swaps the display between account login mode and account creation mode
     */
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

    /**
     * Prevents the user from trying to access an account if there is no data in the account information boxes
     */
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

    /**
     * Tells the GameDriver to run the loginUser method, and closes the stage if the account login process is successful
     */
    @FXML
    public void LogInToAccount() {
        if (m_GameDriver.loginUser(usernameBox.getText(), passwordBox.getText())) {
            userSet = true;
            stage.close();
        } else {
            badValueLabel.setText("Incorrect Username or Password");
            badValueLabel.setVisible(true);
        }
    }

    /**
     * Tells the GameDriver to run the createUser method, and closes the stage if the account creation process is successful
     */
    @FXML
    public void CreateNewAccount() throws FileNotFoundException {
        if (usernameBox.getText().matches("[A-Za-z0-9]+")) {
            if (m_GameDriver.createUser(usernameBox.getText(), passwordBox.getText())){
                userSet = true;
                stage.close();
            } else {
                badValueLabel.setText("Cannot create an account with this username/password");
                badValueLabel.setVisible(true);
            }
        } else {
            badValueLabel.setText("Username must only contain alphanumeric characters");
            badValueLabel.setVisible(true);
        }
    }

    /**
     * Tells the GameDriver to store information in the Guest account if the user does not want to use any specific account
     */
    @FXML
    public void PlayAsGuest() {
        m_GameDriver.playAsGuest();
        userSet = true;
        stage.close();
    }

    /**
     * Ensures that the GameDriver sends information to the Guest account if the user attempts to exit the login process without accessing an account
     * @param e the event associated with the window closing attempt (unused)
     */
    private void closeWindowEvent(WindowEvent e){
        System.exit(1);
    }
}
