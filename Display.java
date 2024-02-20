
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Application;

import java.io.IOException;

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
	
	@Override
	public void start(Stage stage) throws IOException {
		// Load the FXML file.
		FXMLLoader loader = new FXMLLoader(getClass().getResource("Display.fxml"));
		// Set the controller for the FXML.
		loader.setController(m_Controller);
		
		// Load the scene.
		Parent root = loader.load();
		
		// Create and set the scene.
		Scene scene = new Scene(root);
		stage.setScene(scene);
		stage.setTitle("Wordle Game");
		
		// Configure and show the stage.
		stage.setResizable(false);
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