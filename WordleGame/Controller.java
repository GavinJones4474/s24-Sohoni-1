package WordleGame;

import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Controller extends Application{

	private char[][] inputLetters;
	private int letterIndex = 0;
	public static GameDriver m_GameDriver;

    @FXML
    GridPane gridPane;

    public static void main(String[] args) {
        launch(args);
    }

    @FXML
    public void initialize() {
        m_GameDriver = new GameDriver(this);
    }

	@Override
	public void start(Stage stage) throws IOException {
		FXMLLoader loader = new FXMLLoader(getClass().getResource("Display.fxml"));
		Parent root = loader.load();
		Scene scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
	}

    /**
     * @param letter
     */
    @FXML
    public void addLetter(char letter) {
        if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES && letterIndex < inputLetters[0].length) {
            inputLetters[m_GameDriver.getUsedGuesses()][letterIndex++] = letter;
        }
    }

    @FXML
    public void removeLetter() {
        if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES) {
            inputLetters[m_GameDriver.getUsedGuesses()][--letterIndex] = '\0';
        }
    }

    @FXML
    public void submitGuess() {
        if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES) {
            if (letterIndex == inputLetters[0].length && sendGuessToController()) {
                letterIndex = 0;
            } else {
                //TODO: Flash active row red when a bad guess is submitted
            }
        }
    }

	private Boolean sendGuessToController(){
		if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES){
			char[] guessLetters = inputLetters[m_GameDriver.getUsedGuesses()];
			StringBuilder word = new StringBuilder();
			for (char c : guessLetters){
				word.append(c);
			}
			return m_GameDriver.guessWord(word.toString());
		}
		return false;
	}

	public void getUserStats(){

	}

    @FXML
    public void pressHint() {
        m_GameDriver.giveHintLetter();
    }

    public void addHint(char c, int hintIndex) {
        ObservableList<Node> textFields = gridPane.getChildren();
        TextField textField = (TextField) textFields.get(hintIndex);
		textField.setText(String.valueOf(c).toUpperCase());
        System.out.println(c + " is at " + hintIndex);
    }

    public void setNextRowColors(String colors) {

    }

	/**
	 *
	 * @param word
	 */
	public Boolean setSeedWord(String word){
		return false;
	}

	/**
	 *
	 * @param colors
	 */
	public void updateWordWithColors(String colors){

    }
}