package WordleGame;

import java.io.*;
import java.util.HashMap;
import java.util.Objects;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:12:10 PM
 */
public class UserDataTable {

	private final HashMap<String, User> users = new HashMap<>();
	private final User guestUser;

	/**
	 *
	 */
	public UserDataTable() throws IOException {
		File directory = new File(System.getProperty("user.dir") + "/Resources/UserData/");
		for (File f : Objects.requireNonNull(directory.listFiles())){
			String username = f.getName();
			BufferedReader in = new BufferedReader(new FileReader(f));
			User newUser = new User(username, in.readLine());
			users.put(username, newUser);
			newUser.userType = in.readLine();
			newUser.guessCount = Integer.parseInt(in.readLine());
			newUser.gameCount = Integer.parseInt(in.readLine());
			String[] characterCounts = in.readLine().split(" ");
			for (int i=0; i<26; ++i){
				newUser.guessedLetters[i] = Integer.parseInt(characterCounts[i]);
			}
			int wordsToRead = Integer.parseInt(in.readLine());
			for (int i=0; i<wordsToRead; ++i){
				String[] wordData = in.readLine().split(" ");
				newUser.guessedWords.put(wordData[0], Integer.parseInt(wordData[1]));
			}
		}
		if (users.containsKey("Guest")) guestUser=users.get("Guest"); else guestUser = new User("Guest", "Guest");
	}

	/**
	 *
	 * @param username
	 * @param password
	 * @return
	 */
	public User addUser(String username, String password) {
		if (!users.containsKey(username)) {
			users.put(username, new User(username, password));
			return users.get(username);
		} else return null;
	}

	/**
	 *
	 * @param username
	 * @param password
	 * @return
	 */
	public User getUser(String username, String password) {
		if (!users.containsKey(username) && users.get(username).confirmLogin(username, password)) {
			return users.get(username);
		} else return null;
	}

	/**
	 *
	 * @return
	 */
	public User getGuestUser() {
		return guestUser;
	}

	/**
	 * 
	 * @param username
	 */
	public boolean hasAccount(String username){
		return users.containsKey(username);
	}
}