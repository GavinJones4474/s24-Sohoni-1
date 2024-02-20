
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Application;

import java.io.IOException;
import java.util.Objects;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:41 PM
 */
public class Display extends Application{

	private char[][] inputLetters;
	public Controller m_Controller;
	public GameDriver m_GameDriver;
	
	public Display() {
		// You could initialize the Controller here or in the start method.
		m_Controller = new Controller();
	}
	public static void main(String[] args) {
		launch(args);
	}
	@Override
	public void start(Stage stage) throws IOException {
		FXMLLoader loader = new FXMLLoader(getClass().getResource("Display.fxml"));
		loader.setController(m_Controller);
		Parent root = loader.load();
		Scene scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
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

	public void addHint(char c, int hintIndex){
		System.out.println(c + " is at " + hintIndex);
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