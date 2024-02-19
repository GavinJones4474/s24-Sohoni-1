
import javafx.stage.Stage;
import javafx.application.Application;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Display extends Application{

	private char[] inputLetters;
	public Controller m_Controller;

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

	}

	public void removeLetter(){

	}

	/**
	 * 
	 * @param guessLetters
	 */
	public Boolean submitGuess(char[] guessLetters){
		return false;
	}

}