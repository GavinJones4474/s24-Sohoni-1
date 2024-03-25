package WordleGame;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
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
    public static int MAX_GUESSES = 6;
    private int usedGuesses;
    public Controller m_Controller;
    private boolean hintUsed = false;

	/**
	 * Constructor which instantiates all the back-end computation and storage classes
	 * @param controller the Controller connected to this GameDriver
	 */
	public GameDriver(Controller controller){
        guessedWords = new ArrayList<>();
        guessedLetters = new ArrayList<>();
        greenLetters = new ArrayList<>();
        m_Controller = controller;
        this.usedGuesses = 0;
        correctWord = WordDataTable.getRandomWord();
		WordDataTable.updateFromFile("WordlePossibleGuessList.txt");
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
		if (word.length() == WordDataTable.wordLength && usedGuesses < MAX_GUESSES) {
			if (checkWordIsValid(word)) {
				usedGuesses++;
				guessedWords.add(word);
				// Update the word guess count, and if the word does not exist, add it to the map.
				WordDataTable.wordGuessCounts.put(word,
						WordDataTable.wordGuessCounts.getOrDefault(word, 0) + 1);
				addGuessedLetters(word);
				System.out.println("Word: " + word + " is valid");
				if (checkWordIsAnswer(word)) {
					showWinScreen();
				} else {
					m_Controller.setNextRowColors(determineWordColors(word));
				}
				return true;
			} else {
				// TODO: Indicate to the user that the word is not in the word list
				System.out.println("Word: " + word + " is not in the word list");
				return false;
			}
		}
		System.out.println("Word: " + word + " is not of correct length");
		// TODO: Indicate to the user that the word is not of the correct length
		return false;
	}
	
	/**
	 * Add each letter of the word to the guessed letters list.
	 * @param word The word input by the WordleGame.User.
	 */
	private void addGuessedLetters(String word) throws IOException {
		for (int i = 0; i < word.length(); i++) {
			guessedLetters.add(word.charAt(i));
			// Update the letter guess count, and if the word does not exist, add it to the map.
			WordDataTable.letterGuessCounts.put(word.charAt(i),
					WordDataTable.letterGuessCounts.getOrDefault(word.charAt(i), 0) + 1);
		}
		Scanner scanner = new Scanner(new File("Resources/userStats.txt"));
		String prevLetters = "";
		String prevWords = "";
		if(scanner.hasNext()){
			prevLetters = scanner.nextLine();
			System.out.println(prevLetters);
			prevWords = scanner.nextLine();
		}
		FileWriter file = new FileWriter("Resources/userStats.txt");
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
			}
		}
		return String.copyValueOf(result);
	}
	
	/**
	 * Adds a new user to the UserDataTable
	 * @param type the permission level of the created user
	 * @param username the username for the new user (returns false if this value already exists in the table)
	 * @param password the password for the new user
	 * @return a boolean representing whether the user creation process was successful
	 */
	public Boolean createUser(String type, String username, String password){ //TODO: Implement method
		return false;
	}

	/**
	 * Selects a letter the user has not yet found and tells the Controller to display it in the correct location
	 */
	public void giveHintLetter(){
		if(!hintUsed){
			char c = correctWord.charAt((int)(Math.random()*correctWord.length()));
			boolean flag = true;
			while (flag){
				if(greenLetters.contains(c)){
					c = correctWord.charAt((int)(Math.random()*correctWord.length()));
				}else{
					flag = false;
				}
			}
			greenLetters.add(c);
			hintUsed = true;
			m_Controller.addHint(c, correctWord.indexOf(c), usedGuesses);
		}
	}
	
	/**
	 * Checks if the word is valid based on the length and if it exists in the word list.
	 * @param word The word input by the WordleGame.User.
	 */
	private Boolean checkWordIsValid(String word){
		return WordDataTable.words.contains(word);
	}
	
	/**
	 * links active game to a user, allowing for stats to be stored between sessions
	 * @param username user account name
	 * @param password user account password
	 * @return a boolean value indicating whether the login process was successful
	 */
	public Boolean loginUser(String username, String password){ //TODO: Implement method
		return false;
	}

	/**
	 * creates a new user, then logs in to that new user
	 * @param username user account name
	 * @param password user account password
	 * @return a boolean value indicating whether the account creation process was successful
	 */
	public Boolean createUser(String username, String password){ //TODO: Implement method
		return false;
	}

	/**
	 * Tells UserDataTable to swap to the guest profile
	 */
	public void playAsGuest() {

	}
	
	/**
	 * Basic getter for usedGuesses
	 * @return an int representing the number of accepted guesses
	 */
	public int getUsedGuesses() {
		return usedGuesses;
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
		label.setStyle("-fx-text-fill: white");
		numGuessed.setStyle("-fx-text-fill: white");
		number.setStyle("-fx-text-fill: white");
		VBox layout= new VBox(10);
		layout.getChildren().addAll(label, numGuessed, number);
		layout.setAlignment(Pos.CENTER);
		Scene winScene = new Scene(layout, 300, 250);
		layout.setStyle("-fx-background-color: black");
		winScreen.setScene(winScene);
		winScreen.show();
	}

}