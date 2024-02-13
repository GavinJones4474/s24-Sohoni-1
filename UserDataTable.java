import java.io.PrintWriter;
import java.util.HashSet;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:12:10 PM
 */
public class UserDataTable {

	private PrintWriter storageFile;
	private HashSet<User> users;

	public UserDataTable(){

	}

	public void finalize() throws Throwable {

	}

	/**
	 * 
	 * @param type
	 * @param stats
	 * @param username
	 * @param password
	 * @param guessedWords
	 * @param guessedLetters
	 */
	public Boolean addUser(String type, String stats, String username, String password, String guessedWords, String guessedLetters){
		return false;
	}

	/**
	 * 
	 * @param username
	 * @param password
	 */
	public String[] getUserData(String username, String password){
		return null;
	}

	/**
	 * 
	 * @param user
	 */
	public Boolean hasAccount(String user){
		return false;
	}

}