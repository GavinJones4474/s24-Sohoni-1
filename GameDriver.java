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
	private Integer numberOfGuesses;
	public WordDataTable m_WordDataTable;
	public Display m_Display;
	public UserDataTable m_UserDataTable;
	public Controller m_Controller;

	public GameDriver(){

	}

	/**
	 * 
	 * @param word
	 */
	private Boolean checkWordIsAnswer(String word){
		return false;
	}

	/**
	 * 
	 * @param word
	 */
	private Boolean checkWordIsValid(String word){
		if (word.length() != 5) {
			return false;
		} else {
			return true;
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
		m_Controller.addHint(c);
	}

	/**
	 * 
	 * @param word
	 */
	public String guessWord(String word){
		return "";
	}

	/**
	 * 
	 * @param username
	 * @param password
	 */
	public Boolean loginUser(String username, String password){
		return false;
	}

}