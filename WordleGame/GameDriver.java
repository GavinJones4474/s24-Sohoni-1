package WordleGame;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Scanner;

/**
 * Performs the core logic operations of the Wordle Game
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:51 PM
 */
public class GameDriver {
    
    private String correctWord;
    private ArrayList<Character> guessedLetters;
    private ArrayList<String> guessedWords;
    private ArrayList<Character> greenLetters;
	private ArrayList<Character> yellowLetters;
	private String guessWordsFile;
	private String answerWordsFile;
    public int MAX_GUESSES;
	private String wordsFile;
    private int usedGuesses;
    public Controller m_Controller;
	public WordDataTable guessDataTable;
	public WordDataTable targetWordTable;
	public UserDataTable m_UserDataTable;
	public User activeUser;
    private boolean hintUsed = false;
	private ArrayList<String> possibleWords = new ArrayList<>();

	/**
	 * Constructor which instantiates all the back-end computation and storage classes
	 * @param controller the Controller connected to this GameDriver
	 */
    public GameDriver(Controller controller) throws IOException{
        guessedWords = new ArrayList<>();
        guessedLetters = new ArrayList<>();
        greenLetters = new ArrayList<>();
		yellowLetters = new ArrayList<>();
        m_Controller = controller;
		usedGuesses = 0;
		MAX_GUESSES = controller.MAX_GUESSES;
		guessDataTable = new WordDataTable(controller);
		targetWordTable = new WordDataTable(controller);
		guessWordsFile = System.getProperty("java.class.path");
		guessWordsFile = guessWordsFile.substring(0, guessWordsFile.indexOf("s24-sohoni-1")) + "s24-sohoni-1/Resources/WordlePossibleGuessList.txt";
        guessDataTable.updateFromFile(guessWordsFile);
		answerWordsFile = guessWordsFile.substring(0, guessWordsFile.indexOf("s24-sohoni-1")) + "s24-sohoni-1/Resources/WordlePossibleAnswerList.txt";
		targetWordTable.updateFromFile(answerWordsFile);
        correctWord = targetWordTable.getRandomWord();
		m_UserDataTable = new UserDataTable();
		activeUser = m_UserDataTable.getGuestUser();
		possibleWords = targetWordTable.words;
    }

	public void reset(){
		guessedWords = new ArrayList<>();
		guessedLetters = new ArrayList<>();
		greenLetters = new ArrayList<>();
		yellowLetters = new ArrayList<>();
		correctWord = targetWordTable.getRandomWord();
		usedGuesses = 0;
		hintUsed = false;
		possibleWords = targetWordTable.words;
	}

	/**
	 * Getter for targetWord
	 * @return A string representing the target word
	 */
	private String getTargetWord(){
		return correctWord;
	}
	
	/**
	 * Determines if a word is the same as the target word.
	 * @param word The word input by the WordleGame.User.
	 */
	private Boolean checkWordIsAnswer(String word){
		return Objects.equals(correctWord, word);
	}
	
	/**
	 * Updates game whenever the player submits a new word.
	 * @param word The word input by the WordleGame.User.
	 */
	public Boolean guessWord(String word) throws IOException {
		word = word.toLowerCase();
		if (word.length() == guessDataTable.wordLength && usedGuesses < MAX_GUESSES) {
			if (checkWordIsValid(word)) {
				usedGuesses++;
				guessedWords.add(word);
				// Update the word guess count, and if the word does not exist, add it to the map.
				guessDataTable.wordGuessCounts.put(word,
						guessDataTable.wordGuessCounts.getOrDefault(word, 0) + 1);
				addGuessedLetters(word);
				activeUser.addGuess(word, checkWordIsAnswer(word));
				System.out.println("Word: " + word + " is valid");
				m_Controller.setRowColors(determineWordColors(word));
				if (checkWordIsAnswer(word) || usedGuesses >= MAX_GUESSES) activeUser.saveData();
				if (checkWordIsAnswer(word)) {
					for (int i = 0; i < word.length(); i++) {
						greenLetters.add(word.charAt(i));
					}
					showWinScreen();
				}
				updatePossibleWords();
				return true;
			} else {
				// TODO: Indicate to the user that the word is not in the word list
				System.out.println("Word: " + word + " is not in the word list");
				return false;
			}
		}
		System.out.println("Word: " + word + " is not of correct length");
		System.out.println(guessDataTable.wordLength);
		// TODO: Indicate to the user that the word is not of the correct length
		return false;
	}
	
	/**
	 * Add each letter of the word to the guessed letters list.
	 * @param word The word input by the WordleGame.User.
	 */
	private void addGuessedLetters(String word) throws IOException {
		String fileLocation = System.getProperty("java.class.path");
		fileLocation = fileLocation.substring(0,fileLocation.indexOf("s24-sohoni-1")) + "s24-sohoni-1/";
		for (int i = 0; i < word.length(); i++) {
			guessedLetters.add(word.charAt(i));
			// Update the letter guess count, and if the word does not exist, add it to the map.
			guessDataTable.letterGuessCounts.put(word.charAt(i),
					guessDataTable.letterGuessCounts.getOrDefault(word.charAt(i), 0) + 1);
		}
		Scanner scanner = new Scanner(new File(fileLocation+"Resources/userStats.txt"));
		String prevLetters = "";
		String prevWords = "";
		if(scanner.hasNext()){
			prevLetters = scanner.nextLine();
			System.out.println(prevLetters);
			prevWords = scanner.nextLine();
		}
		FileWriter file = new FileWriter(fileLocation+"Resources/userStats.txt");
		for (int i = 0; i < word.length(); i++) {
			file.write(word.charAt(i)+ ", ");
		}
		file.write(prevLetters + "\n" + word + ", " + prevWords);
		file.close();
	}
	
	/**
	 * Determine the color that the display should show for each letter
	 * @param word The word input by the user
	 * @return a string of the same length as the input word, with a '+' in every green index, a '-' in every yellow
	 * 			index, and a ' ' in every grey index
	 */
	private String determineWordColors(String word){
		char[] target = correctWord.toCharArray();
		char[] result = word.toCharArray();
		char[] wordArray = word.toCharArray();
		for (int i=0; i<word.length(); ++i){
			if (target[i]==wordArray[i]) {
				greenLetters.add(wordArray[i]);
				wordArray[i] = '_';
				target[i] = '_';
				result[i] = '+';
			} else result[i] = ' ';
		}
		for (int i=0; i<word.length(); ++i){
			int index = String.copyValueOf(target).indexOf(wordArray[i]);
			if (wordArray[i]!='_' && index!=-1){
				result[i] = '-';
				target[index] = '_';
				yellowLetters.add(wordArray[i]);
			}
		}
		return String.copyValueOf(result);
	}

	/**
	 * Selects a letter the user has not yet found and tells the Controller to display it in the correct location
	 */
	public void giveHintLetter(){
		if(!hintUsed){
			ArrayList<String> hints = possibleWords;
			while (hints.size() > MAX_GUESSES-usedGuesses+1){
				hints.remove((int)(Math.random()*hints.size()));
			}
			if(!hints.contains(correctWord)){
				hints.set((int)(Math.random()*hints.size()), correctWord);
			}
			m_Controller.addHint(hints);
//			char c = correctWord.charAt((int)(Math.random()*correctWord.length()));
//			boolean flag = true;
//			while (flag){
//				if(greenLetters.contains(c)){
//					c = correctWord.charAt((int)(Math.random()*correctWord.length()));
//				}else{
//					flag = false;
//				}
//			}
//			greenLetters.add(c);
//			hintUsed = true;
//			m_Controller.addHint(c, correctWord.indexOf(c), usedGuesses);
		}
	}
	
	/**
	 * Checks if the word is valid based on the length and if it exists in the word list.
	 * @param word The word input by the WordleGame.User.
	 */
	private Boolean checkWordIsValid(String word){
		return guessDataTable.words.contains(word);
	}
	
	/**
	 * links active game to a user, allowing for stats to be stored between sessions
	 * @param username user account name
	 * @param password user account password
	 * @return a boolean value indicating whether the login process was successful
	 */
	public boolean loginUser(String username, String password){
		User temp = m_UserDataTable.getUser(username, password);
		if (temp != null) activeUser = temp;
		return temp != null;
	}

	/**
	 * Adds a new user to the UserDataTable if no interference is detected, then logs in to that new user
	 * @param username the username for the new user (returns false if this value already exists in the table)
	 * @param password the password for the new user
	 * @return a boolean representing whether the user creation process was successful
	 */
	public boolean createUser(String username, String password) throws FileNotFoundException {
		User temp = m_UserDataTable.addUser(username, password);
		if (temp != null) activeUser = temp;
		return temp != null;
	}

	/**
	 * Tells UserDataTable to swap to the guest profile
	 */
	public void playAsGuest() {
		activeUser = m_UserDataTable.getGuestUser();
	}

	/**
	 * Basic getter for usedGuesses
	 * @return an int representing the number of accepted guesses
	 */
	public int getUsedGuesses() {
		return usedGuesses;
	}

	public String getCorrectWord() {
		return correctWord;
	}

	public void setGuessWordsFile(String newFile){
		this.guessWordsFile = newFile;
		guessDataTable.updateFromFile(newFile);
		//System.out.println(guessDataTable.showWords());
	}
	public String getGuessWordsFile(){
		return guessWordsFile;
	}

	public void setAnswerWordsFile(String newFile){
		this.answerWordsFile = newFile;
		targetWordTable.updateFromFile(newFile);
		this.correctWord = targetWordTable.getRandomWord();
		//System.out.println(targetWordTable.showWords());
	}
	public String getAnswerWordsFile(){
		return answerWordsFile;
	}

	/**
	 * Creates and displays a victory screen showing information about how many guesses the game took
	 */
	private void showWinScreen() {
		Stage winScreen = new Stage();
		winScreen.setTitle("Word Guessed");
		Label label = new Label("Word Guessed You Win!");
		Label numGuessed = new Label("Amount of Guesses:");
		Label number = new Label (Integer.toString(usedGuesses));
		Button newGameButton = new Button("Play Again");
		Button closeButton = new Button("Close");
		closeButton.setOnAction(event -> {
			winScreen.close();
		});
		newGameButton.setOnAction(event -> {
			m_Controller.playAgain();
			winScreen.close();
		});
		label.setStyle("-fx-text-fill: white");
		numGuessed.setStyle("-fx-text-fill: white");
		number.setStyle("-fx-text-fill: white");
		VBox layout= new VBox(10);
		HBox buttons = new HBox(10);
		buttons.getChildren().addAll(newGameButton, closeButton);
		buttons.setAlignment(Pos.CENTER);
		layout.getChildren().addAll(label, numGuessed, number, buttons);
		layout.setAlignment(Pos.CENTER);
		Scene winScene = new Scene(layout, 300, 250);
		layout.setStyle("-fx-background-color: black");
		winScreen.setScene(winScene);
		winScreen.show();
	}

	public void setCorrectWord(String word){
		correctWord = word;
	}

	public void updatePossibleWords(){
		for (Character greenLetter : greenLetters) {
			int x = 0;
			while (x < possibleWords.size()) {
				if (possibleWords.get(x).charAt(correctWord.indexOf(greenLetter)) == greenLetter) {
					x++;
				} else {
					possibleWords.remove(x);
				}
			}
		}
		for (Character yellowLetter : yellowLetters) {
			int y = 0;
			while (y < possibleWords.size()) {
				if (possibleWords.get(y).contains("" + yellowLetter)) {
					y++;
				} else {
					possibleWords.remove(y);
				}
			}
		}
		if (possibleWords.size()<MAX_GUESSES-usedGuesses){
			m_Controller.hintOff();
		}
	}

}