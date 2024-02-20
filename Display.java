
import javafx.stage.Stage;
import javafx.application.Application;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Display extends Application{

	private char[][] inputLetters;
	public Controller m_Controller;
	public GameDriver m_GameDriver;

	public Display(){

	}

	@Override
	public void start(Stage stage) throws Exception {
		
	}

	/**
	 * 
	 * @param letter
	 */
	public void addLetter(char letter){

	}

	public void pressHint(){
		m_Controller.giveHintLetter();
	}

	public void addHint(char c){
		System.out.println(c);
	}

	public void setNextRowColors(String colors) {

	}

	public void removeLetter(){

	}

	public Boolean submitGuess(){
		if (m_GameDriver.getUsedGuesses()<GameDriver.MAX_GUESSES){
			char[] guessLetters = inputLetters[m_GameDriver.getUsedGuesses()];
			StringBuilder word = new StringBuilder();
			for (char c : guessLetters){
				word.append(c);
			}
			 return m_Controller.guessWord(word.toString());
		}
		return false;
	}

}