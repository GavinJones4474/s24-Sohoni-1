package WordleGame;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.application.Application;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Display implements Initializable {

	private char[][] inputLetters;
	private int letterIndex = 0;
	public Controller m_Controller;
	public GameDriver m_GameDriver;
	private TextField[][] textFields = new TextField[6][5];

	@FXML
	private GridPane gridPane;


	public Display() {
		// You could initialize the Controller here or in the start method.
		m_Controller = new Controller();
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

	private Boolean sendGuessToController() {
		if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES) {
			char[] guessLetters = inputLetters[m_GameDriver.getUsedGuesses()];
			StringBuilder word = new StringBuilder();
			for (char c : guessLetters) {
				word.append(c);
			}
			return m_Controller.guessWord(word.toString());
		}
		return false;
	}

	@FXML
	public void pressHint() {
		m_Controller.giveHintLetter();
	}

	public void addHint(char c, int hintIndex) {
		System.out.println(c + " is at " + hintIndex);
	}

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
				textFields[i][j].setStyle("-fx-text-fill: black");
				textFields[i][j].setFont(Font.font(18));
				textFields[i][j].setAlignment(Pos.CENTER);
				textFields[i][j].setStyle("-fx-text-inner-color: transparent");


				//Adding basic Wordle functionality
				//Only allows one letter per box
				textFields[i][j].textProperty().addListener((observable, oldValue, newValue) -> {
					if (newValue.length() > 1) {
						textFields[row][col].setText(oldValue);
					}
				});

				//Moves to next text field after a letter is entered
				textFields[i][j].setOnKeyReleased(event -> {
					if (col < 4 && !textFields[row][col].getText().isEmpty()) {
						textFields[row][col + 1].requestFocus();
						textFields[row][col].setStyle("-fx-border-color: black");
					} else if (col == 4 && !textFields[row][col].getText().isEmpty()) {
						textFields[row][col].setStyle("-fx-border-color: black");
					} else {
						textFields[row][col].setStyle("-fx-border-color: -fx-box-border");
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
}