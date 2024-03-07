package WordleGame;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Holds all the display information and any methods that allow a user to interact with the game
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Controller implements Initializable{

	// internal variables
	private char[][] inputLetters;
	private int letterIndex = 0;
	public GameDriver m_GameDriver;
	private LoginPage m_LoginPage;
	// Display.fxml fx-id variables
	private TextField[][] textFields = new TextField[6][5];
	@FXML
	private Button hintButton;
	@FXML
	private GridPane gridPane;

	public Controller() throws IOException {
		// Start initialization chain
		m_GameDriver = new GameDriver(this);
		FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("LoginPage.fxml"));
		Scene loginScene = new Scene(loginLoader.load());
		m_LoginPage = loginLoader.getController();
		Stage loginStage = new Stage();
		loginStage.setScene(loginScene);
		m_LoginPage.setM_GameDriver(m_GameDriver);
		m_LoginPage.setStage(loginStage);
		loginStage.showAndWait();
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
	public void removeLetter() {
		if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES) {
			inputLetters[m_GameDriver.getUsedGuesses()][--letterIndex] = '\0';
		}
	}

	/**
	 * FXML method which runs the guess submission process
	 */
	@FXML
	public void submitGuess() {
		if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES) {
			StringBuilder guess = new StringBuilder();
			// Get the current guess row
			int currentGuessRow = m_GameDriver.getUsedGuesses();
			// Iterate through the columns in the current row to read the guess horizontally
			for (int col = 0; col < textFields[currentGuessRow].length; col++) {
				guess.append(textFields[currentGuessRow][col].getText());
			}
			System.out.println("Guess: " + guess);
			if(m_GameDriver.guessWord(guess.toString().toLowerCase())) {
				for (int c = 0; c < 5; c++) {
					textFields[currentGuessRow][c].setMouseTransparent(true);
					textFields[currentGuessRow][c].setFocusTraversable(false);
					textFields[currentGuessRow + 1][0].requestFocus();
				}
			}
		} else {
			//TODO: Flash active row red when a bad guess is submitted
		}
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
	public void addHint(char c, int hintIndex, int usedGuesses){
		System.out.println(c + " is at " + hintIndex);
		textFields[usedGuesses][hintIndex].setText(String.valueOf(c));
		hintButton.setDisable(true);
	}

	/**
	 * Used by GameDriver to tell the display what colors to make each letter in a submitted guess
	 * @param colors a string of the same length as the target word, with each character representing the color of a letter cell
	 */
	public void setNextRowColors(String colors) {

	}

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 5; j++) {
				final int row = i;
				final int col = j;
				textFields[i][j] = new TextField();
				gridPane.add(textFields[i][j], j, i);
				textFields[i][j].setPrefHeight(45.833);
				textFields[i][j].setPrefWidth(45.833);
				textFields[i][j].setStyle("-fx-background-color: black; -fx-border-color: grey; -fx-text-fill: white");
				textFields[i][j].setFont(Font.font(18));
				textFields[i][j].setAlignment(Pos.CENTER);

				//Adding basic Wordle functionality
				//Only allows one letter per box
				textFields[i][j].textProperty().addListener((observable, oldValue, newValue) -> {
					if (newValue.length() > 1) {
						textFields[row][col].setText(oldValue);
					}
				});
				
				// Set the onKeyPressed event handler for each TextField
				textFields[i][j].setOnKeyPressed(event -> {
					if (event.getCode() == KeyCode.ENTER) {
						handleEnterPress(event);
						if (row == 5) {
							System.out.println("Game Over");
						}
					}
				});

				//Moves to next text field after a letter is entered
				textFields[i][j].setOnKeyReleased(event -> {
					if (event.getCode() == KeyCode.DELETE || event.getCode() == KeyCode.BACK_SPACE) {
						if (col > 0) {
							textFields[row][col - 1].requestFocus();
							textFields[row][col].setStyle("-fx-border-color: grey; -fx-background-color: black; -fx-text-fill: white");
						} else {
							textFields[row][col].setStyle("-fx-border-color: grey; -fx-background-color: black; -fx-text-fill: white");
						}
					} else if (col < 4 && !textFields[row][col].getText().isEmpty()) {
						textFields[row][col + 1].requestFocus();
						textFields[row][col].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
					} else if (col == 4 && !textFields[row][col].getText().isEmpty()) {
						textFields[row][col].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
					} else {
						textFields[row][col].setStyle("-fx-border-color: grey; -fx-background-color: black; -fx-text-fill: white");
					}
				});

				//Only allows letters to be types in the textFields/All uppercase
				textFields[i][j].textProperty().addListener((observable, oldValue, newValue) -> {
					textFields[row][col].setText(newValue.toUpperCase());
					if (!newValue.matches("^[a-zA-Z]*$")) {
						textFields[row][col].setText(oldValue);
					}
				});
			}
		}

	}

	@FXML
	public void handleEnterPress(KeyEvent event) {
		if (event.getCode() == KeyCode.ENTER) {
			submitGuess(); // Adjust this method to not require parameters
		}
	}
}