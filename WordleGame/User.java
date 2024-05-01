package WordleGame;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Objects;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:12:21 PM
 */
public class User {

	int[] guessedLetters = new int[26];
	HashMap<String, Integer> guessedWords = new HashMap<>();
	int guessCount = 0;
	int gameCount = 0;
	double totalTimeSpent = 0;
	private String password;
	String username;
	String userType = "User";

	/**
	 *
	 * @param username The string to identify the user
	 * @param password The string to validate the user
	 */
	public User(String username, String password){
		this.username = username;
		this.password = password;
	}

	/**
	 *
	 * @param username The string to identify the user
	 * @param password The string to validate the user
	 */
	public User(String username, String password, String userType){
		this.username = username;
		this.password = password;
		this.userType = userType;
	}

	/**
	 *
	 * @param username The string to identify the user
	 * @param password The string to validate the user
	 * @return if the information is correct
	 */
	public boolean confirmLogin(String username, String password) {
		return Objects.equals(username, this.username) && Objects.equals(password, this.password);
	}

	/**
	 * 
	 * @param guess users guessed word
	 */
	public void addGuess(String guess, boolean gameEnd, double timeSpent) {
		if (gameEnd) {
			++gameCount;
			totalTimeSpent += timeSpent; // Add time spent for this game
		}
		++guessCount;
		for (char c : guess.toCharArray()) {
			++guessedLetters[c-97];
		}
		if (guessedWords.containsKey(guess)) guessedWords.put(guess, guessedWords.get(guess)+1);
		else guessedWords.put(guess, 1);
	}

	public void addGame(){
		gameCount++;
	}

	public void saveData() {
		String location = System.getProperty("user.home")+"/AppData/Local/s24-sohoni-1/UserData/";
		if (!Files.exists(Path.of(location))) new File(location).mkdirs();
		try (PrintWriter out = new PrintWriter(location+username+".txt")) {
			out.println(password);
			out.println(userType);
			out.println(guessCount);
			out.println(gameCount);
			out.println(totalTimeSpent);
			for (int i = 0; i < 26; ++i) {
				out.print(guessedLetters[i] + " ");
			}
			out.print("\n");
			out.println(guessedWords.size());
			for (String key : guessedWords.keySet()) {
				out.println(key + " " + guessedWords.get(key));
			}
		} catch (FileNotFoundException e) {
			System.out.println("User data save failed");
		}
	}

	public String getUsername(){
		return username;
	}
}