import java.util.ArrayList;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:51 PM
 */
public class GameDriver {

	private String correctWord;
	private ArrayList<Character> guessedLetters;
	private ArrayList<String> guessedWords;
	private ArrayList<Character> greenLetters;
	private Integer numberOfGuesses;
	public static int MAX_GUESSES = 6;
	private int usedGuesses;
	public WordDataTable m_WordDataTable;
	public Display m_Display;
	public UserDataTable m_UserDataTable;
	public Controller m_Controller;

	public GameDriver(){
		this.usedGuesses = 0;
	}

	/**
	 *
	 * @return
	 */
	private String getTargetWord(){
		return "";
	}

	/**
	 * 
	 * @param word
	 */
	private Boolean checkWordIsAnswer(String word){
		return false;
	}

	/**
	 * Checks if the word is valid based on the length and if it exists in the word list.
	 * @param word User input word.
	 */
	private Boolean checkWordIsValid(String word){
		if (word.length() == WordDataTable.wordLength) {
			if (WordDataTable.words.contains(word)) {
				usedGuesses++;
				guessedWords.add(word);
				// Update the word guess count, and if the word does not exist, add it to the map.
				WordDataTable.wordGuessCounts.put(word,
						WordDataTable.wordGuessCounts.getOrDefault(word, 0) + 1);
				addGuessedLetters(word);
				return true;
			} else {
				// Indicate to the user that the word is not in the word list
				return false;
			}
		}
		// Indicate to the user that the word is not of the correct length
		return false;
	}
	
	/**
	 * Add each letter of the word to the guessed letters list.
	 * @param word word entered by the user.
	 */
	private void addGuessedLetters(String word) {
		for (int i = 0; i < word.length(); i++) {
			guessedLetters.add(word.charAt(i));
			if(word.charAt(i)==correctWord.charAt(i)){
				greenLetters.add(word.charAt(i));
			}
			// Update the letter guess count, and if the word does not exist, add it to the map.
			WordDataTable.letterGuessCounts.put(word.charAt(i),
					WordDataTable.letterGuessCounts.getOrDefault(word.charAt(i), 0) + 1);
		}
	}

	/**
	 * 
	 * @param type
	 * @param username
	 * @param password
	 */
	public Boolean createUser(String type, String username, String password){
		return false;
	}

	/**
	 * 
	 * @param word
	 */
	private String determineWordColors(String word){
		return "";
	}

	public void giveHintLetter(){
		char c = correctWord.charAt((int)(Math.random()*correctWord.length()));
		boolean flag = true;
		while (flag){
			if(greenLetters.contains(c)){
				c = correctWord.charAt((int)(Math.random()*correctWord.length()));
			}else{
				flag = false;
			}
		}
		m_Controller.addHint(c);
	}

	/**
	 * 
	 * @param word
	 */
	public String guessWord(String word){
		if (checkWordIsValid(word)){
			determineWordColors(word);
			return word;
		} else {
			return "Not A Valid Word";
		}
	}

	/**
	 * 
	 * @param username
	 * @param password
	 */
	public Boolean loginUser(String username, String password){
		return false;
	}

	public int getUsedGuesses() {
		return usedGuesses;
	}
}