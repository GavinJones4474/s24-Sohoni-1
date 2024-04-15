package WordleGame;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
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
	private String password;
	String username;
	String userType = "User";

	/**
	 *
	 * @param username
	 * @param password
	 */
	public User(String username, String password){
		this.username = username;
		this.password = password;
	}

	/**
	 *
	 * @param username
	 * @param password
	 * @return
	 */
	public boolean confirmLogin(String username, String password) {
		return Objects.equals(username, this.username) && Objects.equals(password, this.password);
	}

	/**
	 * 
	 * @param newPassword
	 */
	public void changePassword(String newPassword){
		password = newPassword;
	}

	/**
	 * 
	 * @param guess
	 */
	public void addGuess(String guess, boolean gameEnd){
		if (gameEnd) ++gameCount;
		++guessCount;
		for (char c : guess.toCharArray()) {
			++guessedLetters[c-97];
		}
		if (guessedWords.containsKey(guess)) guessedWords.put(guess, guessedWords.get(guess)+1);
		else guessedWords.put(guess, 1);
	}

    /**
     * Calculates the average amount of guesses it takes a user to guess the word
     * @return - average amount of guesses to guess the word
     */
    public double getAverageGuesses(){
        return (double) guessCount/gameCount;
    }

	public void saveData() throws FileNotFoundException {
		String location = System.getProperty("java.class.path");
		location = location.substring(0,location.indexOf("s24-sohoni-1")) + "s24-sohoni-1/Resources/UserData/"+username+".txt";
		PrintWriter out = new PrintWriter(location);
		out.println(password);
		out.println(userType);
		out.println(guessCount);
		out.println(gameCount);
		for (int i=0; i<26; ++i){
			out.print(guessedLetters[i]+" ");
		}
		out.print("\n");
		out.println(guessedWords.size());
		for (String key : guessedWords.keySet()){
			out.println(key+" "+guessedWords.get(key));
		}
		out.close();
	}

	public String getUsername(){
		return username;
	}
}