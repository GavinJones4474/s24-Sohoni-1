package WordleGame;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;
import java.io.File;
import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Holds all the display information and any methods that allow a user to interact with the game
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Controller implements Initializable {

	// internal variables
	public static final int MAX_GUESSES = 6;
	public static final int MAX_WORD_LENGTH = 8;
	public static final int TIMER_INITIAL_VALUE = 60;
	public URL location;
	public TextArea hintDisplay;
	public VBox settingsButtons;
	public HBox mainButtons;
	public VBox userList;
	public ScrollPane userListContainer;
	public Button sortButton;
	private final ArrayList<Button> keyBoardButtons = new ArrayList<>();
	public TextArea popUp;
	public TextArea averageGuess;
	public Label wordDisplay;
	public TextField correctWordBox;
	public Button setWordButton;
	public Button statsButton;
	private int letterIndex = 0;
	private int wordLength;
	public GameDriver m_GameDriver;
	private TextField[][] textFields;
	public WordDataTable guessDataTable;
	public boolean initialized = false;
    public boolean timerInitialized = false;
	private LoginPage m_LoginPage;
	// fx-id variables for gameplay
	@FXML
	private Button hintButton;
	@FXML
	private CheckBox hardMode;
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
	private Button backButton, userStatsButton, changeGuessVocabButton, changeAnswerVocabButton;
	@FXML
	private HBox topRowHBox, homeRowHBox, bottomRowHBox;
	@FXML
	private final ToggleGroup group = new ToggleGroup();
	@FXML
	private RadioButton length3, length4, length5, length6, length7, length8;
	@FXML
	private Pane challengingWordsPane;
	@FXML
	private TextArea textAreaChallengingWords;
	private HashMap<String, Integer> wordChallengeMap;
	private String wordChallengeSortMode = "difficulty";
	@FXML
	private Button settingsButton;
	@FXML
	private Button playAgainButton;
	private Button enterButton;
	private Button deleteButton;
	private Timeline countdownTimer;
	private Integer countdownTime;
	@FXML
	private Label countdownLabel = new Label();
	FileChooser fileChooser = new FileChooser();
	private boolean hintOn = true;
	private String viewedUser;
	private boolean sortAlphabetical = true;
	private boolean popUpShown = false;
	private boolean wordGuessed = false;
	private boolean gameOver = false;
	private boolean valid = true;
	private int gameWon = 0;
	private boolean isAdmin = false;

	Stage lossScreen;

	/**
	 * Instantiates all the back-ends for the display and ensures everything is set up before the game starts
	 * @throws IOException occurs if there was an error while saving data to the stat storage file
	 */
	public Controller() throws IOException {
		// Start initialization chain
		m_GameDriver = new GameDriver(this);
		guessDataTable = m_GameDriver.guessDataTable;
		this.wordLength = guessDataTable.wordLength;
		this.textFields = new TextField[MAX_GUESSES][MAX_WORD_LENGTH];
		// Prepare login page
		FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/Resources/LoginPage.fxml"));
		Scene loginScene = new Scene(loginLoader.load());
		m_LoginPage = loginLoader.getController();
		Stage loginStage = new Stage();
		loginStage.setScene(loginScene);
		m_LoginPage.setM_GameDriver(m_GameDriver);
		m_LoginPage.setStage(loginStage);
		loginStage.showAndWait(); //ensure gameplay stage does not display until the login process is complete
		initialized = true;
	}


	/**
	 * FXML method which removes the last input character from the internal array
	 */
	@FXML
	public void removeLetter() {
		if (m_GameDriver.getUsedGuesses() < MAX_GUESSES && letterIndex >= 0) {
			int row = m_GameDriver.getUsedGuesses();
			if (letterIndex >= 8) {
				letterIndex = 7;
			}
			int col = letterIndex;
			if (textFields[row][col].getText().equals("")) {
				if (col > 0) {
					col--;
					if (!textFields[row][col].getText().equals("")) {
						textFields[row][col].setText("");
						textFields[row][col].setStyle("-fx-border-color: gray; -fx-background-color: black; -fx-text-fill: white");
						textFields[row][col].requestFocus();
						letterIndex--;
					}
				} else {
					textFields[row][col].requestFocus();
				}
			} else {
				textFields[row][col].setText("");
				textFields[row][col].setStyle("-fx-border-color: gray; -fx-background-color: black; -fx-text-fill: white");
				letterIndex--;
				updateFocus();
			}
		}
	}

	/**
	 * FXML method which runs the guess submission process
	 */
	@FXML
	public void submitGuess() throws IOException {
		if (m_GameDriver.getUsedGuesses() < MAX_GUESSES) {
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
				valid = true;
				if (hardMode.isSelected()) {
					for (int c = 0; c < wordLength; c++) {
						textFields[currentGuessRow][c].setText("");
					}
				}
				if (!timerInitialized) {
					countdownTimer.play();
					timerInitialized = true;
				}
				for (int c = 0; c < wordLength; c++) {
					textFields[currentGuessRow][c].setMouseTransparent(true);
					textFields[currentGuessRow][c].setFocusTraversable(false);
					correctGuessTransition(textFields[currentGuessRow][c]);
				}
				if (currentGuessRow + 1 < MAX_GUESSES) textFields[currentGuessRow + 1][0].requestFocus();
				else playAgainButton.requestFocus();
				letterIndex = 0;
			}

			if (guess.toString().toLowerCase().equals(m_GameDriver.getCorrectWord())) {
				wordGuessed = true;
				countdownTimer.stop();
				hintButton.setDisable(true);
				for (int i = 0; i < MAX_GUESSES; i++) {
					for (int j = 0; j < wordLength; j++) {
						textFields[i][j].setMouseTransparent(true);
						textFields[i][j].setFocusTraversable(false);
						textFields[i][j].setEditable(false);
						textFields[i][j].setDisable(true);
						textFields[i][j].setOpacity(1);
						for (Button key : keyBoardButtons){
							key.setDisable(true);
						}
						enterButton.setDisable(true);
						deleteButton.setDisable(true);
					}
				}
			}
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
	 * @param hints the list of hints given
	 */
	public void addHint(ArrayList<String> hints) {
		hintDisplay.setVisible(true);
		String temp = "";
		for (String hint : hints) {
			temp = temp + " " + hint;
		}
		hintDisplay.setText(temp);
		hintOn = false;
		hintButton.setDisable(true);
		updateFocus();
	}

	/**
	 * Used by GameDriver to tell the display what color to make a keyboard button
	 * @param letter the letter of the button to be updated
	 * @param colorStyle the color to make the button
	 */
	public void updateKeyboardButtonStyle(String letter, String colorStyle) {
		if(!hardMode.isSelected()){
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
					} else if (colorStyle.contains("grey") && !currentStyle.contains("green") && !currentStyle.contains("#DAA520")) {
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
		makeGridPane();
		centerGridPane(wordLength);
		length3.setToggleGroup(group);
		length4.setToggleGroup(group);
		length5.setToggleGroup(group);
		length6.setToggleGroup(group);
		length7.setToggleGroup(group);
		length8.setToggleGroup(group);
		length5.setSelected(true);

		hintDisplay.setMouseTransparent(true);
		popUp.setMouseTransparent(true);
		hintButton.setCursor(Cursor.HAND);
		playAgainButton.setCursor(Cursor.HAND);
		statsButton.setCursor(Cursor.HAND);
		//Making the keyboard below

		String[] topRowKeys = "QWERTYUIOP".split("");
		String[] homeRowKeys = "ASDFGHJKL".split("");
		String[] bottomRowKeys = "ZXCVBNM".split("");

		// Adding backspace key
		deleteButton = new Button("Delete");
		deleteButton.setPrefSize(75, 40);
		deleteButton.setOnMouseEntered(event -> {
			//deleteButton.setPrefSize(82.5, 44);
			deleteButton.setCursor(Cursor.HAND);
		});
		deleteButton.setOnMouseExited(event -> {
			deleteButton.setPrefSize(75, 40);
		});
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
		enterButton = new Button("Enter");
		enterButton.setPrefSize(61, 40);
		enterButton.setOnMouseEntered(event -> {
			//enterButton.setPrefSize(67.1, 44);
			enterButton.setCursor(Cursor.HAND);
		});
		enterButton.setOnMouseExited(event -> {
			enterButton.setPrefSize(61, 40);
		});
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

		initializeTimer(); // Initialize the countdown timer
		countdownLabel.setText("Time left: " + (countdownTime+1) + " seconds"); // setting the initial countdown label time

		String fileLocation = System.getProperty("user.home")+"/AppData/Local/s24-sohoni-1/UserData/"+m_GameDriver.getActiveUser().getUsername()+".txt";
		Scanner scanner = null;
		try {
			scanner = new Scanner(new File(fileLocation));
		} catch (FileNotFoundException e) {
			throw new RuntimeException(e);
		}
		scanner.nextLine();
		if(scanner.nextLine().equals("Admin")){
			isAdmin = true;
		}
		wordDisplay.setText("Current Word: " + m_GameDriver.getCorrectWord().toUpperCase());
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
			button.setMaxSize(40, 40);
			button.setOnMouseEntered(event -> {
				//button.setPrefSize(44, 44);
				button.setCursor(Cursor.HAND);
			});
			/* button.setOnMouseExited(event -> {
				button.setPrefSize(40, 40);
			}); */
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
	private void updateFocus() {
		if(!gameOver){
			int currentGuessRow = m_GameDriver.getUsedGuesses();
			if (letterIndex < 0) letterIndex = 0;
			if (letterIndex < guessDataTable.wordLength) {
				textFields[currentGuessRow][letterIndex].requestFocus();
			}else if(letterIndex == guessDataTable.wordLength) {
				textFields[currentGuessRow][letterIndex - 1].requestFocus();
			}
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
			if (letterIndex < guessDataTable.wordLength && textFields[currentGuessRow][letterIndex].getText().isEmpty()) {
				textFields[currentGuessRow][letterIndex].setText(letter);
				textFields[currentGuessRow][letterIndex].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
				letterIndex++;
			} else {
				if (letterIndex < guessDataTable.wordLength - 1) {
					letterIndex++;
					textFields[currentGuessRow][letterIndex].setText(letter);
					textFields[currentGuessRow][letterIndex].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
				}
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
	public void backButton() {
		userCommonLetters.setText("");
		userCommonWords.setText("");
		gridPane.setVisible(true);
		mainButtons.setVisible(true);
		userCommonLetters.setVisible(false);
		scrollPaneLetters.setVisible(false);
		userCommonWords.setVisible(false);
		scrollPaneWords.setVisible(false);
		challengingWordsPane.setVisible(false);
		backButton.setVisible(false);
		settingsButtons.setVisible(false);
		hintDisplay.setVisible(!hintOn);
		topRowHBox.setVisible(true);
		homeRowHBox.setVisible(true);
		bottomRowHBox.setVisible(true);
		userListContainer.setVisible(false);
		sortButton.setVisible(false);
		averageGuess.setVisible(false);
		wordDisplay.setVisible(false);
		setWordButton.setVisible(false);
		correctWordBox.setVisible(false);
		updateFocus();
	}

	private void makeGridPane() {
		gridPane.setPrefHeight(326);
		gridPane.setPrefWidth(270 + ((3) * 46));
		for (int i = 0; i < MAX_GUESSES; i++) {
			for (int j = 0; j < MAX_WORD_LENGTH; j++) {
				addTextFields(i, j, textFields);
			}
		}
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
		textFields[i][j].setMouseTransparent(true);
		textFields[i][j].setFocusTraversable(true);
		textFields[0][0].setMouseTransparent(false);
		textFields[0][0].setFocusTraversable(true);

		//Adding basic Wordle functionality: Only allows one letter per box
		textFields[i][j].textProperty().addListener((observable, oldValue, newValue) -> {
			if (newValue.length() > 1) {
				textFields[row][col].setText(oldValue);
			}
		});

		textFields[i][j].addEventFilter(KeyEvent.KEY_PRESSED, event -> {
			if (event != null){
				switch (event.getCode()) {
					case DOWN, UP, LEFT, RIGHT -> event.consume();
				}
			}
		});

		textFields[i][j].addEventFilter(KeyEvent.KEY_PRESSED ,event -> {
			if (event != null) {
				if (event.getCode().equals(KeyCode.DELETE) || event.getCode().equals(KeyCode.BACK_SPACE)){
					event.consume();
					removeLetter();
				}
			}
		});

		//Moves to next text field after a letter is entered
		textFields[i][j].setOnKeyPressed(event -> {
			if (col < wordLength - 1 && !textFields[row][col].getText().isEmpty()) {
				letterIndex++;
				textFields[row][col + 1].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
				textFields[row][col + 1].requestFocus();
			} else if (col == wordLength - 1 && !textFields[row][col].getText().isEmpty()) {
				textFields[row][col].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
			} else {
				textFields[row][col].setStyle("-fx-border-color: white; -fx-background-color: black; -fx-text-fill: white");
			}
			if (event.getCode() == KeyCode.ENTER) {
				try {
					handleEnterPress(event);
				} catch (IOException e) {
					throw new RuntimeException(e);
				}
				if (row == MAX_GUESSES-1 && !wordGuessed && valid) {
					showLossScreen();
				}
			} //else if (event.getCode() == KeyCode.TAB) updateFocus();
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

	public void showLossScreen() {
		gameOver = true;
		gameWon = 1;
		m_GameDriver.activeUser.addGame();
		m_GameDriver.activeUser.saveData();
		lossScreen = new Stage();
		lossScreen.setTitle("Word Not Guessed");
		Label label = new Label("Word Not Guessed You Lose");
		Label numGuessed = new Label("Correct Word Was:");
		Label wordLabel = new Label(m_GameDriver.getCorrectWord());
		Button newGameButton = new Button("Play Again");
		Button closeButton = new Button("Close");
        Label Time = new Label("Time Took: " + (TIMER_INITIAL_VALUE - countdownTime) + " seconds");
		countdownTimer.stop();
		lossScreen.setOnCloseRequest(event -> {
			m_GameDriver.activeUser.saveData();
			gridPane.setOpacity(1);
		});
		closeButton.setOnAction(event -> {
			m_GameDriver.activeUser.saveData();
			lossScreen.close();
			gridPane.setOpacity(1);
		});
		newGameButton.setOnAction(event -> {
			playAgain();
			m_GameDriver.activeUser.saveData();
			lossScreen.close();
		});
		label.setStyle("-fx-text-fill: white");
		numGuessed.setStyle("-fx-text-fill: white");
		wordLabel.setStyle("-fx-text-fill: white");
		Time.setStyle("-fx-text-fill: white");
		VBox layout= new VBox(10);
		HBox buttons = new HBox(10);
		buttons.getChildren().addAll(newGameButton, closeButton);
		buttons.setAlignment(Pos.CENTER);
		layout.getChildren().addAll(label, numGuessed, wordLabel,Time, buttons);
		layout.setAlignment(Pos.CENTER);
		Scene winScene = new Scene(layout, 300, 250);
		layout.setStyle("-fx-background-color: black");
		lossScreen.setScene(winScene);
		lossScreen.show();
		hintButton.setDisable(true);
		enterButton.setDisable(true);
		deleteButton.setDisable(true);
		for (Button key : keyBoardButtons) {
			key.setDisable(true);
		}
	}

	@FXML
	public void changeGuessVocab() throws MalformedURLException {
		try{
			fileChooser.setTitle("Open Resource File");
			URL file = fileChooser.showOpenDialog(null).toURL();
			if (file != null) {
				System.out.println(file);
				m_GameDriver.setGuessWordsFile(file);
				if (wordLength != guessDataTable.wordLength) {
					wordLength = guessDataTable.wordLength;
					m_GameDriver.setAnswerWordsFile(file);
				}
				centerGridPane(wordLength);
				playAgain();
			}
		}catch (NullPointerException e){
			System.out.println("No file selected");
		}
	}

	@FXML
	public void changeAnswerVocab() throws MalformedURLException {
		try{
			fileChooser.setTitle("Open Resource File");
			URL file = fileChooser.showOpenDialog(null).toURL();
			if (file != null) {
				System.out.println(file);
				m_GameDriver.setAnswerWordsFile(file);
				if (wordLength != m_GameDriver.targetWordTable.wordLength) {
					wordLength = m_GameDriver.targetWordTable.wordLength;
					m_GameDriver.setAnswerWordsFile(file);
				}
				centerGridPane(wordLength);
				playAgain();
			}
		}catch (NullPointerException e){
			System.out.println("No file selected");
		}
	}

	public int getWordLength() {
		return guessDataTable.wordLength;
	}
	// Initialize the countdown timer
	private void initializeTimer() {
		countdownTime = TIMER_INITIAL_VALUE-1; // Countdown
		countdownTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateCountdown()));
		countdownTimer.setCycleCount(Timeline.INDEFINITE);
	}

	private void resetTimer() {
		if (countdownTimer != null) {
			countdownTimer.stop(); // Stop the current timer
		}
		timerInitialized = false;
		countdownTime = TIMER_INITIAL_VALUE; // Reset the countdown time
		countdownLabel.setText("Time left: "+TIMER_INITIAL_VALUE+" seconds"); // Reset the label
	}

	public void setGameWon(){
		gameWon = 2;
	}


	private void updateCountdown() {
		if (countdownTime > 0) {
			if (countdownTime == 1) {
				countdownLabel.setText("Time left: " + countdownTime + " second");
			} else {
				countdownLabel.setText("Time left: " + countdownTime + " seconds");
			}
			countdownTime--;
		} else {
			showLossScreen();
			countdownTimer.stop();
			countdownLabel.setText("Time's up!");
			for (int i = 0; i < MAX_GUESSES; i++) {
				for (int j = 0; j < wordLength; j++) {
					textFields[i][j].setMouseTransparent(true);
					textFields[i][j].setFocusTraversable(false);
					textFields[i][j].setEditable(false);
					textFields[i][j].setDisable(true);
					textFields[i][j].setOpacity(1);
				}
			}
			hintButton.setDisable(true);
			enterButton.setDisable(true);
			deleteButton.setDisable(true);
			for (Button key : keyBoardButtons) {
				key.setDisable(true);
			}
		}
	}


	@FXML
	public void settings(){
		mainButtons.setVisible(false);
		settingsButtons.setVisible(true);
		gridPane.setVisible(false);
		backButton.setVisible(true);
		topRowHBox.setVisible(false);
		homeRowHBox.setVisible(false);
		bottomRowHBox.setVisible(false);
		hintDisplay.setVisible(false);
		wordDisplay.setVisible(isAdmin);
		setWordButton.setVisible(isAdmin);
		correctWordBox.setVisible(isAdmin);
		userStatsButton.setVisible(isAdmin);
		changeAnswerVocabButton.setVisible(isAdmin);
		changeGuessVocabButton.setVisible(isAdmin);
		if (isAdmin && Objects.equals(m_GameDriver.correctWordSelectionType, "challenging")) challengingWordsPane.setVisible(true);
	}

	@FXML
	public void playAgain() {
		for (int i = 0; i < MAX_GUESSES; i++) {
			for (int j = 0; j < textFields[i].length; j++) {
				textFields[i][j].setText("");
				textFields[i][j].setStyle("-fx-background-color: black; -fx-border-color: grey; -fx-text-fill: white");
				textFields[i][j].setDisable(false);
				textFields[i][j].setEditable(true);
			}
		}
		for (Button button : keyBoardButtons) {
			button.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-border-color: white");
		}
		textFields[0][0].requestFocus();
		resetTimer();
		hintDisplay.setVisible(false);
		hintOn = true;
		letterIndex = 0;
		hintButton.setDisable(false);
		enterButton.setDisable(false);
		deleteButton.setDisable(false);
		for (Button key : keyBoardButtons) {
			key.setDisable(false);
		}
		gameOver = false;
		wordGuessed = false;
		if(gameWon == 2){
			m_GameDriver.closeWinScreen();
		}else if(gameWon == 1){
			lossScreen.close();
		}
		gameWon = 0;
		m_GameDriver.reset();
		wordDisplay.setText("Current Word: " + m_GameDriver.getCorrectWord().toUpperCase());
		if (!guessDataTable.getWords().contains(m_GameDriver.getCorrectWord())) {
			m_GameDriver.setCorrectWord(guessDataTable.getRandomWord());
		}
	}
		/**
		 * Assembles the stats page information, then takes away the game view and pulls up the stats page
		 */
		@FXML
		public void viewStats() throws FileNotFoundException {
			gridPane.setVisible(false);
			mainButtons.setVisible(false);
			userCommonLetters.setVisible(true);
			scrollPaneLetters.setVisible(true);
			userCommonWords.setVisible(true);
			scrollPaneWords.setVisible(true);
			backButton.setVisible(true);
			userCommonWords.setDisable(true);
			userCommonLetters.setDisable(true);
			topRowHBox.setVisible(false);
			homeRowHBox.setVisible(false);
			bottomRowHBox.setVisible(false);
			hintDisplay.setVisible(false);
			ArrayList<String> words = new ArrayList<>();
			ArrayList<Integer> freq = new ArrayList<>();
			String[] alphabet = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};
			String fileLocation = System.getProperty("user.home")+"/AppData/Local/s24-sohoni-1/UserData/"+m_GameDriver.getActiveUser().getUsername()+".txt";
			Scanner scanner = new Scanner(new File(fileLocation));
			String str = "";
			scanner.nextLine();
			scanner.nextLine();
			double numGuesses = Double.parseDouble(scanner.nextLine());
			double numGames = Double.parseDouble(scanner.nextLine());
			averageGuess.setText("Average Guess: " + numGuesses/(numGames));
			averageGuess.setVisible(true);
			for (String s : alphabet) {
				str = str + s + ": " + scanner.next() + "\n";
			}
			scanner.nextLine();
			scanner.nextLine();
			while (scanner.hasNext()){
				words.add(scanner.next());
				freq.add(Integer.parseInt(scanner.next()));
			}
			ArrayList<String> wordsCopy = words;
			Collections.sort(words);
			String str1 = "";
			for (String word : words) {
				str1 = str1 + word + ": " + freq.get(wordsCopy.indexOf(word)) + "\n";
			}
			userCommonLetters.setText(str);
			userCommonWords.setText(str1);
		}

	public void hintOff(){
		hintButton.setDisable(true);
	}

	/**
	 * Resizes and centers the GridPane based on the new word length.
	 * @param wordLength - length of the word to resize to.
	 */
	private void centerGridPane(int wordLength) {
		gridPane.getChildren().clear();
		gridPane.setAlignment(Pos.CENTER);
		gridPane.getColumnConstraints().clear();
		for (int cols = 0; cols < wordLength; cols++){
			ColumnConstraints columnConstraints = new ColumnConstraints();
			gridPane.getColumnConstraints().add(columnConstraints);
		}
		for (int i = 0; i < MAX_GUESSES; i++) {
			for (int j = 0; j < wordLength; j++) {
				addTextFields(i, j, textFields);

			}
		}
	}

	public void userStatsSelect() {
		userList.getChildren().clear();
		settingsButtons.setVisible(false);
		userListContainer.setVisible(true);
		wordDisplay.setVisible(false);
		setWordButton.setVisible(false);
		correctWordBox.setVisible(false);
		challengingWordsPane.setVisible(false);
		int sum = 0;
		HashMap<String, User> users = m_GameDriver.getUsers();
		for (String key : users.keySet()) {
			if(key.length()>sum){
				sum = key.length();
			}
		}
		userListContainer.setPrefWidth(sum * 8);
		for (String key : users.keySet()) {
			Button button = createButton(key);
			button.setMinWidth(sum *8);
			userList.getChildren().add(button);
		}
	}

	private Button createButton(String buttonText) {
		Button button = new Button(buttonText);

		// Set an action handler for the button
		button.setOnAction(event -> {
			try {
				handleButtonClick(buttonText);
			} catch (FileNotFoundException e) {
				throw new RuntimeException(e);
			}
		});

		return button;
	}

	private void handleButtonClick(String buttonText) throws FileNotFoundException {
		System.out.println("Button clicked: " + buttonText);
		gridPane.setVisible(false);
		mainButtons.setVisible(false);
		userCommonLetters.setVisible(true);
		scrollPaneLetters.setVisible(true);
		userCommonWords.setVisible(true);
		scrollPaneWords.setVisible(true);
		backButton.setVisible(true);
		userCommonWords.setDisable(true);
		userCommonLetters.setDisable(true);
		hintDisplay.setVisible(false);
		topRowHBox.setVisible(false);
		homeRowHBox.setVisible(false);
		bottomRowHBox.setVisible(false);
		userListContainer.setVisible(false);
		sortButton.setVisible(true);
		viewedUser = buttonText;
		ArrayList<String> words = new ArrayList<>();
		ArrayList<Integer> freq = new ArrayList<>();
		String[] alphabet = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};
		String fileLocation = System.getProperty("user.home")+"/AppData/Local/s24-sohoni-1/UserData/"+buttonText+".txt";
		Scanner scanner = new Scanner(new File(fileLocation));
		String str = "";
		for (int i = 0; i < 4; i++) {
			scanner.nextLine();
		}
		for (String s : alphabet) {
			str = str + s + ": " + scanner.next() + "\n";
		}
		scanner.nextLine();
		scanner.nextLine();
		while (scanner.hasNext()){
			words.add(scanner.next());
			freq.add(Integer.parseInt(scanner.next()));
		}
		ArrayList<String> wordsCopy = words;
		Collections.sort(words);
		String str1 = "";
		for (String word : words) {
			str1 = str1 + word + ": " + freq.get(wordsCopy.indexOf(word)) + "\n";
		}
		userCommonLetters.setText(str);
		userCommonWords.setText(str1);
	}

	public void sortLists() throws FileNotFoundException {
		String str1 = "";
		String str = "";
		String fileLocation = System.getProperty("user.home")+"/AppData/Local/s24-sohoni-1/UserData/"+viewedUser+".txt";
		Scanner scanner = new Scanner(new File(fileLocation));
		for (int i = 0; i < 4; i++) {
			scanner.nextLine();
		}
		ArrayList<String> words = new ArrayList<>();
		ArrayList<Integer> freq = new ArrayList<>();
		String[] alphabet = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};
		if(sortAlphabetical){
			sortAlphabetical = false;
			Map<String, Integer> map = new HashMap<>();
			Map<String , Integer> map1 = new HashMap<>();
			for (String s : alphabet) {
				map.put(s, Integer.parseInt( scanner.next()));
			}
			Map<String, Integer> sortedMap = map.entrySet().stream()
					.sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
					.collect(Collectors.toMap(
							Map.Entry::getKey,
							Map.Entry::getValue,
							(e1, e2) -> e1,
							LinkedHashMap::new
					));
			for (Map.Entry<String, Integer> entry : sortedMap.entrySet()) {
				str = str + entry.getKey() + ": " + entry.getValue() + "\n";
			}
			scanner.nextLine();
			scanner.nextLine();
			while (scanner.hasNext()){
				words.add(scanner.next());
				freq.add(Integer.parseInt(scanner.next()));
			}
			for(int i=0; i<freq.size(); i++){
				map1.put(words.get(i), freq.get(i));
			}
			Map<String, Integer> sortedMap1 = map1.entrySet().stream()
					.sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
					.collect(Collectors.toMap(
							Map.Entry::getKey,
							Map.Entry::getValue,
							(e1, e2) -> e1,
							LinkedHashMap::new
					));
			for (Map.Entry<String, Integer> entry : sortedMap1.entrySet()) {
				str1 = str1 + entry.getValue() + ": " + entry.getKey() + "\n";
			}
		}else{
			sortAlphabetical = true;
			for (String s : alphabet) {
				str = str + s + ": " + scanner.next() + "\n";
			}
			scanner.nextLine();
			scanner.nextLine();
			while (scanner.hasNext()){
				words.add(scanner.next());
				freq.add(Integer.parseInt(scanner.next()));
			}
			ArrayList<String> wordsCopy = words;
			Collections.sort(words);
			for (String word : words) {
				str1 = str1 + word + ": " + freq.get(wordsCopy.indexOf(word)) + "\n";
			}
		}
		userCommonLetters.setText(str);
		userCommonWords.setText(str1);
	}

	@FXML
	private void changeTo3() {
		location = Objects.requireNonNull(getClass().getResource("/Resources/3letterwords.txt"));
		m_GameDriver.setGuessWordsFile(location);
		m_GameDriver.setAnswerWordsFile(location);
		wordLength = 3;
		centerGridPane(3);
		playAgain();
	}
	@FXML
	private void changeTo4() {
		location = Objects.requireNonNull(getClass().getResource("/Resources/4letterwords.txt"));
		m_GameDriver.setGuessWordsFile(location);
		m_GameDriver.setAnswerWordsFile(location);
		wordLength = 4;
		centerGridPane(4);
		playAgain();
	}
	@FXML
	private void changeTo5() {
		location = Objects.requireNonNull(getClass().getResource("/Resources/WordlePossibleAnswerList.txt"));
		m_GameDriver.setAnswerWordsFile(location);
		location = Objects.requireNonNull(getClass().getResource("/Resources/WordlePossibleGuessList.txt"));
		m_GameDriver.setGuessWordsFile(location);
		wordLength = 5;
		centerGridPane(5);
		playAgain();
	}
	@FXML
	private void changeTo6() {
		location = Objects.requireNonNull(getClass().getResource("/Resources/6letterwords.txt"));
		m_GameDriver.setGuessWordsFile(location);
		m_GameDriver.setAnswerWordsFile(location);
		wordLength = 6;
		centerGridPane(6);
		playAgain();
	}
	@FXML
	private void changeTo7() {
		location = Objects.requireNonNull(getClass().getResource("/Resources/7letterwords.txt"));
		m_GameDriver.setGuessWordsFile(location);
		m_GameDriver.setAnswerWordsFile(location);
		wordLength = 7;
		centerGridPane(7);
		playAgain();
	}

	@FXML
	private void changeTo8() {
		location = Objects.requireNonNull(getClass().getResource("/Resources/8letterwords.txt"));
		m_GameDriver.setGuessWordsFile(location);
		m_GameDriver.setAnswerWordsFile(location);
		wordLength = 8;
		centerGridPane(8);
		playAgain();
	}

	@FXML
	public void setWordSelectionRandom() {
		m_GameDriver.correctWordSelectionType = "random";
		challengingWordsPane.setVisible(false);
	}

	@FXML
	public void setWordSelectionChallenging() {
		m_GameDriver.correctWordSelectionType = "challenging";
		challengingWordsPane.setVisible(isAdmin);
		recalculateWordChallenge();
	}

	@FXML
	public void recalculateWordChallenge() {
		wordChallengeMap = new HashMap<>();
		for (String word : m_GameDriver.targetWordTable.getWords()){
			wordChallengeMap.put(word, m_GameDriver.targetWordTable.estimateWordDifficulty(word));
		}
		resetWordChallengeDisplayText();
	}

	@FXML
	public void sortWordChallenge() {
		if (Objects.equals(wordChallengeSortMode, "difficulty")) {
			wordChallengeSortMode = "alphabetical";
		} else {
			wordChallengeSortMode = "difficulty";
		}
		resetWordChallengeDisplayText();
	}

	public void resetWordChallengeDisplayText() {
		if (Objects.equals(wordChallengeSortMode, "difficulty")) {
			wordChallengeMap = wordChallengeMap.entrySet().stream().sorted(Map.Entry.comparingByValue())
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e2, LinkedHashMap::new));
		} else {
			wordChallengeMap = wordChallengeMap.entrySet().stream().sorted(Map.Entry.comparingByKey())
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e2, LinkedHashMap::new));
		}
		StringBuilder challengingWordsTextOutput = new StringBuilder();
		for (Map.Entry<String, Integer> entry : wordChallengeMap.entrySet()) {
			challengingWordsTextOutput.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
		}
		textAreaChallengingWords.setText(challengingWordsTextOutput.toString());
	}

	public void wiggleAnimation(){
		for (int i = 0; i < wordLength; i++) {
			makeWiggleTimeline(textFields[m_GameDriver.getUsedGuesses()][i]).play();
		}
	}

	private Timeline makeWiggleTimeline(TextField textField){
		Timeline timeline = new Timeline(
				new KeyFrame(Duration.seconds(0), new KeyValue(textField.translateXProperty(), 0)),
				new KeyFrame(Duration.seconds(0.1), new KeyValue(textField.translateXProperty(), 5)),
				new KeyFrame(Duration.seconds(0.2), new KeyValue(textField.translateXProperty(), -5)),
				new KeyFrame(Duration.seconds(0.3), new KeyValue(textField.translateXProperty(), 5)),
				new KeyFrame(Duration.seconds(0.4), new KeyValue(textField.translateXProperty(), -5)),
				new KeyFrame(Duration.seconds(0.5), new KeyValue(textField.translateXProperty(), 0))
		);
		timeline.setCycleCount(1);
		return timeline;
	}

	public void invalidWordDisplay(){
		valid = false;
		popUp.setText("Not in word list");
		TranslateTransition translateTransition = new TranslateTransition(Duration.seconds(1), popUp);
		FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1), popUp);
		popUp.setOpacity(0);
		if (!popUpShown) {
			translateTransition.setToY(0);
			fadeTransition.setToValue(1);
			translateTransition.play();
			fadeTransition.play();
			popUpShown = true;
			translateTransition.setOnFinished(event -> {
				translateTransition.stop();
				fadeTransition.pause();
				FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), popUp);
				fadeOut.setToValue(0);
				fadeOut.play();
				popUpShown = false;
			});
		}
	}

	public void incorrectLengthDisplay(){
		popUp.setText("Not enough letters");
		TranslateTransition translateTransition = new TranslateTransition(Duration.seconds(1), popUp);
		FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1), popUp);
		popUp.setOpacity(0);
		if (!popUpShown) {
			translateTransition.setToY(0);
			fadeTransition.setToValue(1);
			translateTransition.play();
			fadeTransition.play();
			popUpShown = true;
			translateTransition.setOnFinished(event -> {
				translateTransition.stop();
				fadeTransition.pause();
				FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), popUp);
				fadeOut.setToValue(0);
				fadeOut.play();
				popUpShown = false;
			});
		}
	}
	public void correctGuessTransition(TextField textField) {
		RotateTransition rotateTransition = new RotateTransition(new Duration(1000), textField);
		rotateTransition.setFromAngle(0);
		rotateTransition.setToAngle(180);
		rotateTransition.setCycleCount(2);
		rotateTransition.setAutoReverse(true);
		rotateTransition.play();
	}

	public void setWord() {
		String word = correctWordBox.getText().toLowerCase();
		if(word.length()==5) {
			changeTo5();
		}else if(word.length()==4){
			changeTo4();
		} else if (word.length()==3) {
			changeTo3();
		} else if (word.length()==6) {
			changeTo6();
		} else if (word.length()==7) {
			changeTo7();
		} else if (word.length()==8) {
			changeTo8();
		}
		if(word.length()>2 && word.length() < 9){
			m_GameDriver.setCorrectWord(word);
			correctWordBox.clear();
			wordDisplay.setText("Current Word: " + word.toUpperCase());
		}
	}
}