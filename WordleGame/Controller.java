package WordleGame;

import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Holds all the display information and any methods that allow a user to interact with the game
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

    /**
     * Basic initialization constructor
     */
    public Controller() {
        m_GameDriver = new GameDriver(this);
        inputLetters = new char[GameDriver.MAX_GUESSES][m_GameDriver.getWordLength()];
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
        /* scene.setOnKeyPressed(keyEvent -> { // TODO: Replace keyEvent inputs with Mazen/Gavin's textfield input scheme
            System.out.println("KeyEvent: "+keyEvent.getCode());
            if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES) {
                if (keyEvent.getCode().compareTo(KeyCode.DELETE) == 0 || keyEvent.getCode().compareTo(KeyCode.BACK_SPACE) == 0) {
                    removeLetter();
                } else if (keyEvent.getCode().compareTo(KeyCode.ENTER) == 0) {
                    submitGuess();
                } else if (keyEvent.getCode().isLetterKey()) {
                    addLetter(keyEvent.getCode().toString().charAt(0));
                }
            } else System.out.println("Max Guesses Used");
        }); */
		stage.setScene(scene);
		stage.show();
	}

    /**
     * FXML method which adds a letter to the internal array
     * (Does nothing if the input character is not a normal letter)
     * @param letter the letter to be added to the array
     */
    @FXML
    public void addLetter(char letter) {
        if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES && letterIndex<inputLetters[0].length) {
            if (letter>96 && letter<123) letter = (char) (letter-32);
            if (letter>64 && letter<91) inputLetters[m_GameDriver.getUsedGuesses()][letterIndex++] = letter;
        }
    }

    /**
     * FXML method which removes the last input character from the internal array
     */
    @FXML
    public void removeLetter() {
        if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES && letterIndex>0) {
            inputLetters[m_GameDriver.getUsedGuesses()][--letterIndex] = '\0';
        }
    }

    /**
     * FXML method which runs the guess submission process and updates the display colors as necessary
     */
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

    /**
     * Helper method for submitGuess() which does word compiling
     * @return a boolean indicating whether the GameDriver accepted the guess
     */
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

    /**
     * FXML method which runs the hint display when a user requests a hint
     */
    @FXML
    public void pressHint() {
        m_GameDriver.giveHintLetter();
    }

    /**
     * Used by GameDriver to tell the display the location and character for a hint message
     * @param c the character in the hint's location
     * @param hintIndex the index of the character that the hint is indicating
     */
    public void addHint(char c, int hintIndex) {
        ObservableList<Node> textFields = gridPane.getChildren();
        TextField textField = (TextField) textFields.get(hintIndex);
		textField.setText(String.valueOf(c).toUpperCase());
        System.out.println(c + " is at " + hintIndex);
    }

    /**
     * Used by GameDriver to tell the display what colors to make each letter in a submitted guess
     * @param colors a string of the same length as the target word, with each character representing the color of a letter cell
     */
    public void updateWordWithColors(String colors) {
        //TODO: Set textfield colors
    }

	/**
	 * Method for changing what the target word of a game is
	 * @param word the target word for the game to be completed with
     * @return a boolean indicating whether the change could be completed
	 */
	public Boolean setSeedWord(String word){
		return false; //TODO
	}
}