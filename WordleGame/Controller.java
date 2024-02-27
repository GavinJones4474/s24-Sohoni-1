package WordleGame;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:10:28 PM
 */
public class Controller {
	
	public GameDriver m_GameDriver;
	public Display m_Display;
	
	public Controller(Display display){
		m_Display = display;
		this.m_GameDriver = new GameDriver(this);
		display.m_GameDriver = this.m_GameDriver;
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
	 * @param fileName
	 */
	public Boolean enterUserInputFile(String fileName){
		return false;
	}
	
	public void getUserStats(){
	
	}
	
	public void giveHintLetter(){
		m_GameDriver.giveHintLetter();
	}
	
	public void addHint(char c, int hintIndex){
		m_Display.addHint(c, hintIndex);
	}
	
	/**
	 *
	 * @param word
	 */
	public Boolean guessWord(String word){
		return m_GameDriver.guessWord(word);
	}
	
	/**
	 *
	 * @param username
	 * @param password
	 */
	public Boolean loginUser(String username, String password){
		return false;
	}
	
	/**
	 *
	 * @param word
	 */
	public Boolean setSeedWord(String word){
		return false;
	}
	
	/**
	 *
	 * @param colors
	 */
	public void updateWordWithColors(String colors){
	
	}
	
}