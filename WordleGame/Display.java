package WordleGame;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Application;

import java.io.IOException;

/**
 * Holds all the display information and any methods that allow a user to interact with the game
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
		// Start initialization chain
		m_Controller = new Controller(this);
	}

	public static void main(String[] args) {
		launch(args);
	}

	/**
	 * Generates the display window using content from Display.fxml
	 * @param stage the window being used for the game
	 * @throws IOException occurs if the Display.fxml file cannot be located
	 */
	@Override
	public void start(Stage stage) throws IOException {
		FXMLLoader loader = new FXMLLoader(getClass().getResource("Display.fxml"));
		Parent root = loader.load();
		Scene scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
	}

	/**
	 * FXML method which adds a letter to the internal array
	 * (Does nothing if the input character is not a normal letter)
	 * @param letter the letter to be added to the array
	 */
	@FXML
	public void addLetter(char letter){
		if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES && letterIndex<inputLetters[0].length) {
			if (letter>96 && letter<123) letter = (char) (letter-32);
			if (letter>64 && letter<91) inputLetters[m_GameDriver.getUsedGuesses()][letterIndex++] = letter;
		}
	}

	/**
	 * FXML method which removes the last input character from the internal array
	 */
	@FXML
	public void removeLetter(){
		if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES) {
			inputLetters[m_GameDriver.getUsedGuesses()][--letterIndex] = '\0';
		}
	}

	/**
	 * FXML method which runs the guess submission process
	 */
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

	/**
	 * Helper method that runs the string assembly and guess submission process
	 * @return boolean indicating whether the word was accepted as a valid guess
	 */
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

	/**
	 * FXML method which runs the hint display when a user requests a hint
	 */
	@FXML
	public void pressHint(){
		m_Controller.giveHintLetter();
	}

	/**
	 * Used by GameDriver to tell the display the location and character for a hint message
	 * @param c the character in the hint's location
	 * @param hintIndex the index of the character that the hint is indicating
	 */
	public void addHint(char c, int hintIndex){
		System.out.println(c + " is at " + hintIndex);
	}

	/**
	 * Used by GameDriver to tell the display what colors to make each letter in a submitted guess
	 * @param colors a string of the same length as the target word, with each character representing the color of a letter cell
	 */
	public void setNextRowColors(String colors) {

	}
}