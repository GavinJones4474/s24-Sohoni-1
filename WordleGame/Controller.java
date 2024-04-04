package WordleGame;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.File;
import java.io.FileNotFoundException;
import java.net.URL;
import java.util.*;

/**
 * Holds all the display information and any methods that allow a user to interact with the game
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Controller implements Initializable {

	// internal variables
	private char[][] inputLetters;
	private final ArrayList<Button> keyBoardButtons = new ArrayList<>();
	private int letterIndex = 0;
	private int wordLength;
	public GameDriver m_GameDriver;
	private TextField[][] textFields;
	public WordDataTable m_WordDataTable;
	public boolean inititalized = false;
	private LoginPage m_LoginPage;
	// fx-id variables for gameplay
	@FXML
	private Button hintButton;
	@FXML
	private CheckBox hardMode;
	@FXML
	private Button statsButton;
	@FXML
	private GridPane gridPane;
	// fx-id variables for stats view
	@FXML
	private TextArea userCommonLetters;
	@FXML
	private ScrollPane scrollPaneLetters;
	@FXML
	private TextArea userCommonWords;
	@FXML
	private ScrollPane scrollPaneWords;
	@FXML
	private Button backButton;
	@FXML
	private HBox topRowHBox, homeRowHBox, bottomRowHBox;

	@FXML
	private Button changeVocab;

	@FXML
	private Button changeVocabButton;

	@FXML
	private Button settingsButton;

	@FXML
	private CheckBox adminCheck;

	@FXML
	private Button playAgainButton;

	FileChooser fileChooser = new FileChooser();

	/**
	 * Instantiates all the back-ends for the display and ensures everything is set up before the game starts
	 * @throws IOException occurs if there was an error while saving data to the stat storage file
	 */
	public Controller() throws IOException {
		// Start initialization chain
		m_GameDriver = new GameDriver(this);
        m_WordDataTable = m_GameDriver.m_WordDataTable;
		this.wordLength = m_WordDataTable.wordLength;
		this.textFields = new TextField[6][7];
		// Prepare login page
		FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/Resources/LoginPage.fxml"));
		Scene loginScene = new Scene(loginLoader.load());
		m_LoginPage = loginLoader.getController();
		Stage loginStage = new Stage();
		loginStage.setScene(loginScene);
		m_LoginPage.setM_GameDriver(m_GameDriver);
		m_LoginPage.setStage(loginStage);
		loginStage.showAndWait(); //ensure gameplay stage does not display until the login process is complete
		inititalized = true;
	}


	/**
	 * FXML method which removes the last input character from the internal array
	 */
	@FXML
	public void removeLetter() {
		if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES && letterIndex > 0) {
			textFields[m_GameDriver.getUsedGuesses()][--letterIndex].setText("");
			updateFocus();
		}
	}

	/**
	 * FXML method which runs the guess submission process
	 */
	@FXML
	public void submitGuess() throws IOException {
		if (m_GameDriver.getUsedGuesses() < GameDriver.MAX_GUESSES) {
			StringBuilder guess = new StringBuilder();
			// Get the current guess row
			int currentGuessRow = m_GameDriver.getUsedGuesses();
			// Iterate through the columns in the current row to read the guess horizontally
			for (int col = 0; col < textFields[currentGuessRow].length; col++) {
				guess.append(textFields[currentGuessRow][col].getText());
			}
			System.out.println("Guess: " + guess);
			if (m_GameDriver.guessWord(guess.toString().toLowerCase()) &&
					!guess.toString().toLowerCase().equals(m_GameDriver.getCorrectWord())) {
				if (hardMode.isSelected()) {
					for (int c = 0; c < wordLength; c++) {
						textFields[currentGuessRow][c].setText("");
					}
				}
				for (int c = 0; c < wordLength; c++) {
					textFields[currentGuessRow][c].setMouseTransparent(true);
					textFields[currentGuessRow][c].setFocusTraversable(false);
					textFields[currentGuessRow + 1][0].requestFocus();
				}
			}
			letterIndex = 0;
			if (guess.toString().toLowerCase().equals(m_GameDriver.getCorrectWord())) {
				for (int i = 0; i < 6; i++) {
					for (int j = 0; j < wordLength; j++) {
						textFields[i][j].setMouseTransparent(true);
						textFields[i][j].setFocusTraversable(false);
					}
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
	
	@FXML public void setHardMode() {
		textFields[m_GameDriver.getUsedGuesses()][0].requestFocus();
	}

	/**
	 * Used by GameDriver to tell the display the location and character for a hint message
	 * @param c the character in the hint's location
	 * @param hintIndex the index of the character that the hint is indicating
	 */
	public void addHint(char c, int hintIndex, int usedGuesses) {
		System.out.println(c + " is at " + hintIndex);
		textFields[usedGuesses][hintIndex].setText(String.valueOf(c));
		textFields[usedGuesses][hintIndex].requestFocus();
		hintButton.setDisable(true);
		textFields[m_GameDriver.getUsedGuesses()][0].requestFocus();
	}

	/**
	 * Used by GameDriver to tell the display what color to make a keyboard button
	 * @param letter the letter of the button to be updated
	 * @param colorStyle the color to make the button
	 */
	public void updateKeyboardButtonStyle(String letter, String colorStyle) {
		if (!hardMode.isSelected()) {
			for (Button button : keyBoardButtons) {
				if (button.getText().equalsIgnoreCase(letter)) {
					String currentStyle = button.getStyle();
					boolean updateNeeded = false;
					
					if (colorStyle.contains("green")) {
						// Always update if the new color is green
						updateNeeded = true;
					} else if (colorStyle.contains("#DAA520") && !currentStyle.contains("green")) {
						// Update to yellow only if the current color is not green
						updateNeeded = true;
					} else if (colorStyle.contains("grey")) {
						// Update to grey only if there's no current style (initial state)
						updateNeeded = true;
					}
					
					if (updateNeeded) {
						button.setStyle(colorStyle);
						break; // Stop once the correct button is found and updated
					}
				}
			}
		}
	}


	/**
	 * Used by GameDriver to tell the display what colors to make each letter in a submitted guess
	 * @param colors a string of the same length as the target word, with each character representing the color of a letter cell
	 */
	public void setRowColors(String colors) {
		for (int col = 0; col < m_GameDriver.getCorrectWord().length(); col++) {
			if (colors.charAt(col) == '+') {
				textFields[m_GameDriver.getUsedGuesses() - 1][col].setStyle("-fx-background-color: " +
						"green; -fx-border-color: grey; -fx-text-fill: white");
				updateKeyboardButtonStyle(textFields[m_GameDriver.getUsedGuesses() - 1][col].getText(), "-fx-background-color: " +
						"green; " +
						"-fx-border-color: grey; -fx-text-fill: white");
			} else if (colors.charAt(col) == '-') {
				textFields[m_GameDriver.getUsedGuesses() - 1][col].setStyle("-fx-background-color: " +
						"#DAA520; -fx-border-color: grey; -fx-text-fill: white");
				updateKeyboardButtonStyle(textFields[m_GameDriver.getUsedGuesses() - 1][col].getText(), "-fx-background-color: " +
						"#DAA520; " +
						"-fx-border-color: grey; -fx-text-fill: white");

			} else {
				textFields[m_GameDriver.getUsedGuesses() - 1][col].setStyle("-fx-background-color: " +
						"grey; -fx-border-color: grey; -fx-text-fill: white");
				updateKeyboardButtonStyle(textFields[m_GameDriver.getUsedGuesses() - 1][col].getText(), "-fx-background-color: " +
						"grey; " +
						"-fx-border-color: grey; -fx-text-fill: white");
			}
		}
	}

	/**
	 * Prepares the TextField array so the user can view and input words, and adds the event filters which allow for keyboard inputs
	 * @param location unused
	 * @param resources unused
	 */
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		userCommonLetters.setVisible(false);
		scrollPaneLetters.setVisible(false);
		userCommonWords.setVisible(false);
		scrollPaneWords.setVisible(false);
		backButton.setVisible(false);
		makeGridPane();
		//Making the keyboard below
		
		String[] topRowKeys = "QWERTYUIOP".split("");
		String[] homeRowKeys = "ASDFGHJKL".split("");
		String[] bottomRowKeys = "ZXCVBNM".split("");
		
		// Adding backspace key
		Button deleteButton = new Button("Delete");
		deleteButton.setPrefSize(75, 40);
		deleteButton.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-border-color: white");
		deleteButton.setFont(Font.font(16));
		deleteButton.setOnAction(event -> {
			removeLetter();
		});
		bottomRowHBox.getChildren().add(deleteButton);
		
		createKeyboardRow(topRowHBox, topRowKeys);
		createKeyboardRow(homeRowHBox, homeRowKeys);
		createKeyboardRow(bottomRowHBox, bottomRowKeys);
		
		// Adding enter key
		Button enterButton = new Button("Enter");
		enterButton.setPrefSize(60, 40);
		enterButton.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-border-color: white");
		enterButton.setFont(Font.font(16));
		enterButton.setOnAction(event -> {
			try {
				submitGuess();
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		});
		bottomRowHBox.getChildren().add(enterButton);
	}
	/**
	 * Creates a row of buttons for the keyboard
	 * @param hbox the HBox to add the buttons to
	 * @param keys the keys to add to the row
	 */
	private void createKeyboardRow(HBox hbox, String[] keys) {
		for (String key : keys) {
			Button button = new Button(key);
			button.setPrefSize(40, 40);
			button.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-border-color: white");
			button.setFont(Font.font(16));
			button.setOnAction(event -> {
				inputLetter(button.getText()); // Use the centralized input method
			});
			hbox.getChildren().add(button);
			keyBoardButtons.add(button);
		}
	}
	
	/**
	 * Updates the focus based on the current game state, specifically the row and letter index within that row.
	 * This method ensures that the focus is always set to the next expected input field, allowing for a smooth
	 * gameplay experience. If the current letter index is within the bounds of the word length, it requests focus
	 * on the next text field. This method is typically called after each letter input or removal to maintain the
	 * correct focus state.
	 */
	private void updateFocus(){
		int currentGuessRow = m_GameDriver.getUsedGuesses();
		if (letterIndex < m_WordDataTable.wordLength) {
			textFields[currentGuessRow][letterIndex].requestFocus();
		}
	}

	/**
	 * Handles the input of a letter or the action of a backspace from either the on-screen or physical keyboard.
	 * If a letter is input, it is placed in the current guess row and column based on the {@code letterIndex} and
	 * increments the {@code letterIndex} to move the focus to the next position. If "BACKSPACE" is input, it removes
	 * the letter at the current position and decrements the {@code letterIndex}. After handling the input, it updates
	 * the focus to the correct text field.
	 *
	 * @param letter The letter to input or the string "BACKSPACE" to indicate the backspace action. The method
	 *               handles the letter input by updating the text in the current text field and adjusting
	 *               the {@code letterIndex} accordingly. The focus is then updated to reflect the new state.
	 */
	private void inputLetter(String letter) {
		int currentGuessRow = m_GameDriver.getUsedGuesses();
		if (!letter.equals("BACKSPACE")) {
			// Ensure we don't exceed the word length
			if (letterIndex < m_WordDataTable.wordLength) {
				textFields[currentGuessRow][letterIndex].setText(letter);
				letterIndex++;
			}
		} else {
			// Handle backspace functionality
			if (letterIndex > 0) {
				textFields[currentGuessRow][--letterIndex].setText("");
			}
		}
		updateFocus();
	}

	/**
	 * Triggers the submitGuess method if an ENTER keycode is received
	 * @param event the event associated with the enter key press
	 * @throws IOException occurs if there was an error while saving data to the stat storage file
	 */
	@FXML
	public void handleEnterPress(KeyEvent event) throws IOException {
		if (event.getCode() == KeyCode.ENTER) {
			submitGuess();
		}
	}

	/**
	 * Swaps back to the game view from the stats page
	 */
	@FXML
	public void backButton(){
		userCommonLetters.setText("");
		userCommonWords.setText("");
		gridPane.setVisible(true);
		hintButton.setVisible(true);
		statsButton.setVisible(true);
		userCommonLetters.setVisible(false);
		scrollPaneLetters.setVisible(false);
		userCommonWords.setVisible(false);
		scrollPaneWords.setVisible(false);
		backButton.setVisible(false);
		changeVocabButton.setVisible(false);
		playAgainButton.setVisible(true);
		adminCheck.setVisible(true);
		settingsButton.setVisible(adminCheck.isSelected());
		changeVocab.setVisible(false);
	}
	private void makeGridPane() {
		gridPane.setPrefHeight(326);
		gridPane.setPrefWidth(270 + ((2) * 46));

		for (int i = 5; i < 7; i++) {
			ColumnConstraints columnConstraints = new ColumnConstraints();
			columnConstraints.setPrefWidth(100);
			gridPane.getColumnConstraints().add(columnConstraints);
		}
		fillGridPane();

		if (wordLength == 5) {
			for (int y = 0; y < 6; y++) {
				for (int z = 5; z < 7; z++) {
					textFields[y][z].setVisible(false);
				}
			}
		}
	}

	private void fillGridPane() {
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 7; j++) {
				addTextFields(i, j, textFields);
			}
		}
	}

	public void changeWordLength() {
		String location = System.getProperty("java.class.path");
		location = location.substring(0,location.indexOf("s24-sohoni-1")) + "s24-sohoni-1/Resources/WordlePossibleAnswerList.txt";
		if (m_GameDriver.getWordsFile().equals(location)) {
			m_GameDriver.setWordsFile(location.substring(0,location.length()-28) + "common7letterwords.txt");
			wordLength = 7;
			TextField[][] newTextFields = new TextField[6][wordLength];
			for (int x = 0; x < textFields.length; x++) {
				System.arraycopy(textFields[x], 0, newTextFields[x], 0, textFields[x].length);
			}
			gridPane.setPrefWidth(270 + ((wordLength - 5) * 46));
			if (newTextFields[0][6] == null) {
				for (int i = 5; i < wordLength; i++) {
					ColumnConstraints columnConstraints = new ColumnConstraints();
					columnConstraints.setPrefWidth(100);
					gridPane.getColumnConstraints().add(columnConstraints);
				}
			}
			for (int i = 0; i < 6; i++) {
				for (int j = 5; j < wordLength; j++) {
					if (newTextFields[i][j] == null) {
						addTextFields(i, j, newTextFields);
					} else {
						newTextFields[i][j].setVisible(true);
					}
				}
			}
			//int numCols = gridPane.getColumnConstraints().size();
			//System.out.println("Number of columns: " + numCols);
		} else {
			m_GameDriver.setWordsFile(location);
			wordLength = 5;
			for (int j = 0; j < 6; j++) {
				for (int i = 6; i > wordLength - 1; i--) {
					textFields[j][i].setVisible(false);
				}
			}
		}
		System.out.println(m_GameDriver.getWordsFile());
		textFields[0][0].requestFocus();
	}
	

	private void addTextFields(int i, int j, TextField[][] textFields) {
		final int row = i;
		final int col = j;
		textFields[i][j] = new TextField();
		gridPane.add(textFields[i][j], j, i);
		textFields[i][j].setPrefHeight(46);
		textFields[i][j].setPrefWidth(46);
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

		//Moves to next text field after a letter is entered
		textFields[i][j].setOnKeyPressed(event -> {
			if (event.getCode() == KeyCode.DELETE || event.getCode() == KeyCode.BACK_SPACE) {
				if (col > 0) {
					textFields[row][col - 1].requestFocus();
					textFields[row][col].setStyle("-fx-border-color: grey; -fx-background-color: black; -fx-text-fill: white");
				} else {
					textFields[row][col].setStyle("-fx-border-color: grey; -fx-background-color: black; -fx-text-fill: white");
				}
			} else if (col < wordLength - 1 && !textFields[row][col].getText().isEmpty()) {
				textFields[row][col + 1].requestFocus();
				textFields[row][col].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
			} else if (col == wordLength - 1 && !textFields[row][col].getText().isEmpty()) {
				textFields[row][col].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
			} else {
				textFields[row][col].setStyle("-fx-border-color: grey; -fx-background-color: black; -fx-text-fill: white");
			}
			if (event.getCode() == KeyCode.ENTER) {
				try {
					handleEnterPress(event);
				} catch (IOException e) {
					throw new RuntimeException(e);
				}
				if (row == 5) {
					System.out.println("Game Over");
				}
			}
		});

		//Only allows letters to be types in the textFields/All uppercase
		textFields[i][j].textProperty().addListener((observable, oldValue, newValue) -> {
			textFields[row][col].setText(newValue.toUpperCase());
			if (!newValue.matches("^[a-zA-Z]*$")) {
				textFields[row][col].setText(oldValue);
			}
		});
		if (i != 0) {
			textFields[i][j].setMouseTransparent(true);
			textFields[i][j].setFocusTraversable(false);
		}
	}

	public int getWordLength() {
		return m_WordDataTable.wordLength;
	}


	@FXML
	public void adminView(){
		settingsButton.setVisible(!settingsButton.isVisible());
	}

	@FXML
	public void changeVocab(){

		fileChooser.setTitle("Open Resource File");
		File file = fileChooser.showOpenDialog(null);
		if (file != null) {
			String temp = file.getPath();
			System.out.println(file);
			m_WordDataTable.updateFromFile(temp);
		}
//		System.out.println(file.toPath());

	}

	@FXML
	public void settings(){
		adminCheck.setVisible(false);
		changeVocabButton.setVisible(true);
		settingsButton.setVisible(false);
		gridPane.setVisible(false);
		hintButton.setVisible(false);
		statsButton.setVisible(false);
		backButton.setVisible(true);
		playAgainButton.setVisible(false);
		changeVocab.setVisible(true);
	}

	@FXML
	public void playAgain(){
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < textFields[i].length; j++) {
				textFields[i][j].setText("");
				textFields[i][j].setStyle("-fx-background-color: black; -fx-border-color: grey; -fx-text-fill: white");
			}
		}
		for (Button button : keyBoardButtons) {
			button.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-border-color: white");
		}
		textFields[0][0].requestFocus();
		m_GameDriver.reset();
	}
		/**
		 * Assembles the stats page information, then takes away the game view and pulls up the stats page
		 * @throws FileNotFoundException occurs if there is an error while parsing the stat storage file
		 */
		@FXML
		public void viewStats() throws FileNotFoundException {
			gridPane.setVisible(false);
			hintButton.setVisible(false);
			statsButton.setVisible(false);
			userCommonLetters.setVisible(true);
			scrollPaneLetters.setVisible(true);
			userCommonWords.setVisible(true);
			scrollPaneWords.setVisible(true);
			backButton.setVisible(true);
			userCommonWords.setDisable(true);
			userCommonLetters.setDisable(true);
			ArrayList<Character> letters = new ArrayList<>();
			ArrayList<String> words = new ArrayList<>();
			String fileLocation = System.getProperty("java.class.path");
			fileLocation = fileLocation.substring(0,fileLocation.indexOf("s24-sohoni-1")) + "s24-sohoni-1/Resources/userStats.txt";
			Scanner scanner = new Scanner(new File(fileLocation));
			String[] fileChars;
			String[] fileStr;
			if (scanner.hasNext()) {
				fileChars = scanner.nextLine().split(",");
				fileStr = scanner.nextLine().split(",");
			} else {
				fileChars = new String[0];
				fileStr = new String[0];
			}
			for (int i = 0; i < fileChars.length - 1; i++) {
				if (fileChars[i].charAt(0) == ' ') {
					letters.add(fileChars[i].charAt(1));
				} else {
					letters.add(fileChars[i].charAt(0));
				}
			}
			for (int i = 0; i < fileStr.length - 1; i++) {
				if (fileStr[i].charAt(0) == ' ') {
					words.add(fileStr[i].substring(1));
				} else {
					words.add(fileStr[i]);
				}
			}
			Set<Character> distinct = new HashSet<>(letters);
			String str = "";
			ArrayList<Character> orderedLetters = new ArrayList<>();
			for (Character s : distinct) {
				if (orderedLetters.size() >= 1) {
					for (int i = 0; i < orderedLetters.size(); i++) {
						if (Collections.frequency(letters, orderedLetters.get(i)) < Collections.frequency(letters, s)) {
							orderedLetters.add(i, s);
							break;
						}
					}
					if (!orderedLetters.contains(s)) {
						orderedLetters.add(s);
					}
				} else {
					orderedLetters.add(s);
				}
			}
			for (int i = orderedLetters.size() - 1; i >= 0; i--) {
				str = orderedLetters.get(i).toString().toUpperCase() + ": " + Collections.frequency(letters, orderedLetters.get(i)) + "\n" + str;
			}
			Set<String> distinct1 = new HashSet<>(words);
			String str1 = "";
			ArrayList<String> orderedWords = new ArrayList<>();
			for (String t : distinct1) {
				if (orderedWords.size() >= 1) {
					for (int i = 0; i < orderedWords.size(); i++) {
						if (Collections.frequency(words, orderedWords.get(i)) < Collections.frequency(words, t)) {
							orderedWords.add(i, t);
							break;
						}
					}
					if (!orderedWords.contains(t)) {
						orderedWords.add(t);
					}
				} else {
					orderedWords.add(t);
				}
			}
			for (int i = orderedWords.size() - 1; i >= 0; i--) {
				str1 = orderedWords.get(i) + ": " + Collections.frequency(words, orderedWords.get(i)) + "\n" + str1;
			}
			userCommonLetters.setText(str);
			userCommonWords.setText(str1);
		}

		public void changeTo5() {
			if (inititalized) {
				wordLength = 5;
				for (int j = 0; j < 6; j++) {
					for (int i = 6; i > wordLength - 1; i--) {
						textFields[j][i].setVisible(false);
					}
				}
			}
		}
		public void changeTo7() {
			if (inititalized) {
				wordLength = 7;
				TextField[][] newTextFields = new TextField[6][wordLength];
				for (int x = 0; x < textFields.length; x++) {
					System.arraycopy(textFields[x], 0, newTextFields[x], 0, textFields[x].length);
				}
				gridPane.setPrefWidth(270 + ((wordLength - 5) * 46));
				if (newTextFields[0][6] == null) {
					for (int i = 5; i < wordLength; i++) {
						ColumnConstraints columnConstraints = new ColumnConstraints();
						columnConstraints.setPrefWidth(100);
						gridPane.getColumnConstraints().add(columnConstraints);
					}
				}
				for (int i = 0; i < 6; i++) {
					for (int j = 5; j < wordLength; j++) {
						if (newTextFields[i][j] == null) {
							addTextFields(i, j, newTextFields);
						} else {
							newTextFields[i][j].setVisible(true);
						}
					}
				}
			}
		}
}