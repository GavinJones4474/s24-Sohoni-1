package WordleGame;

import java.util.ArrayList;
import java.util.Objects;

/**
 * Performs the core logic operations of the Wordle Game
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:51 PM
 */
public class GameDriver {

	private String correctWord;
	private ArrayList<Character> guessedLetters = new ArrayList<>();
	private ArrayList<String> guessedWords = new ArrayList<>();
	private ArrayList<Character> greenLetters = new ArrayList<>();
	private Integer numberOfGuesses;
	public static int MAX_GUESSES = 6;
	private int usedGuesses = 0;
	private boolean hintUsed = false;
	public WordDataTable m_WordDataTable;
	public UserDataTable m_UserDataTable;
	public Controller m_Controller;

	public GameDriver(Controller controller){
		m_Controller = controller;
		m_WordDataTable = new WordDataTable();
		correctWord = m_WordDataTable.getRandomWord();
	}

	/**
	 * Getter for targetWord
	 * @return A string representing the target word
	 */
	public String getTargetWord(){ //TODO: Implement method
		return "";
	}

	public boolean setTargetWord(String newWord){
		if (usedGuesses==0 && newWord.length()== WordDataTable.wordLength && m_WordDataTable.contains(newWord)){
			correctWord = newWord;
			return true;
		}
		return false;
	}

	/**
	 * Allows other classes to get the length of the correct word
	 * @return
	 */
	public int getWordLength() {
		return WordDataTable.wordLength;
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
	public Boolean guessWord(String word){
		word = word.toLowerCase();
		if (word.length() == WordDataTable.wordLength && usedGuesses < MAX_GUESSES) {
			if (checkWordIsValid(word)) {
				usedGuesses++;
				guessedWords.add(word);
				// Update the word guess count, and if the word does not exist, add it to the map.
				WordDataTable.wordGuessCounts.put(word,
						WordDataTable.wordGuessCounts.getOrDefault(word, 0) + 1);
				addGuessedLetters(word);
				if (checkWordIsAnswer(word)) {
					// TODO: Indicate to user that the guess was correct and the game is over
				} else {
					m_Controller.updateWordWithColors(determineWordColors(word));
				}
				return true;
			} else {
				// TODO: Indicate to the user that the word is not in the word list
				return false;
			}
		}
		// TODO: Indicate to the user that the word is not of the correct length
		return false;
	}
	
	/**
	 * Add each letter of the word to the guessed letters list.
	 * @param word The word input by the WordleGame.User.
	 */
	private void addGuessedLetters(String word) {
		for (int i = 0; i < word.length(); i++) {
			guessedLetters.add(word.charAt(i));
			// Update the letter guess count, and if the word does not exist, add it to the map.
			WordDataTable.letterGuessCounts.put(word.charAt(i),
					WordDataTable.letterGuessCounts.getOrDefault(word.charAt(i), 0) + 1);
		}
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
			m_Controller.addHint(c, correctWord.indexOf(c));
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
	 * Basic getter for usedGuesses
	 * @return an int representing the number of accepted guesses
	 */
	public int getUsedGuesses() {
		return usedGuesses;
	}
}