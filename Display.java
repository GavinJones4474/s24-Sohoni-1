
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Application;

import java.io.IOException;
import java.util.Objects;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Display extends Application {

	private char[][] inputLetters;
	private int letterIndex = 0;
	public Controller m_Controller;
	public GameDriver m_GameDriver;
	
	public Display() {
		// You could initialize the Controller here or in the start method.
		m_Controller = new Controller();
	}

	public static void main(String[] args) {
		launch(args);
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
	 * 
	 * @param letter
	 */
	@FXML
	public void addLetter(char letter){
		if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES && letterIndex<inputLetters[0].length) {
			inputLetters[m_GameDriver.getUsedGuesses()][letterIndex++] = letter;
		}
	}

	@FXML
	public void removeLetter(){
		if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES) {
			inputLetters[m_GameDriver.getUsedGuesses()][--letterIndex] = '\0';
		}
	}

	@FXML
	public void submitGuess(){
		if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES) {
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
			return m_Controller.guessWord(word.toString());
		}
		return false;
	}

	@FXML
	public void pressHint(){
		m_Controller.giveHintLetter();
	}

	public void addHint(char c, int hintIndex){
		System.out.println(c + " is at " + hintIndex);
	}

	public void setNextRowColors(String colors) {

	}
}