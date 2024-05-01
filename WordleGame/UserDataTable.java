package WordleGame;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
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
	private final User adminUser;

	/**
	 *
	 */
	public UserDataTable() throws IOException {
		String pathString = System.getProperty("user.home")+"/AppData/Local/s24-sohoni-1/UserData/";
		if (Files.exists(Path.of(pathString))) {
			File directory = new File(pathString);
			for (File f : directory.listFiles()) {
				String username = f.getName();
				username = username.substring(0, username.length() - 4);
				BufferedReader in = new BufferedReader(new FileReader(f));
				User newUser = new User(username, in.readLine());
				users.put(username, newUser);
				newUser.userType = in.readLine();
				newUser.guessCount = Integer.parseInt(in.readLine());
				newUser.gameCount = Integer.parseInt(in.readLine());
				newUser.totalTimeSpent = Integer.parseInt(in.readLine());
				String[] characterCounts = in.readLine().split(" ");
				for (int i = 0; i < 26; ++i) {
					newUser.guessedLetters[i] = Integer.parseInt(characterCounts[i]);
				}
				int wordsToRead = Integer.parseInt(in.readLine());
				for (int i = 0; i < wordsToRead; ++i) {
					String[] wordData = in.readLine().split(" ");
					newUser.guessedWords.put(wordData[0], Integer.parseInt(wordData[1]));
				}
			}
			if (users.containsKey("Guest")) guestUser = users.get("Guest");
			else {
				guestUser = new User("Guest", "Guest");
				users.put("Guest", guestUser);
				guestUser.saveData();
			}
			if(users.containsKey("Admin")) adminUser = users.get("Admin");
			else{
				adminUser = new User("Admin", "Admin", "Admin");
				users.put("Admin", adminUser);
				adminUser.saveData();
			}
		} else {
			guestUser = new User("Guest", "Guest");
			users.put("Guest", guestUser);
			guestUser.saveData();
			adminUser = new User("Admin", "Admin", "Admin");
			users.put("Admin", adminUser);
			adminUser.saveData();
		}
	}

	/**
	 *
	 * @param username
	 * @param password
	 * @return
	 */
	public User addUser(String username, String password) throws FileNotFoundException {
		if (!users.containsKey(username)) {
			User u = new User(username, password);
			users.put(username, u);
			u.saveData();
			return u;
		} else return null;
	}

	/**
	 *
	 * @param username
	 * @param password
	 * @return
	 */
	public User getUser(String username, String password) {
		String key = getKey(username);
		if (key != null && users.get(key).confirmLogin(username, password)) {
			return users.get(key);
		} else return null;
	}

	private String getKey(String username) {
		for (String key : users.keySet()){
			if (Objects.equals(username, key)) return key;
		}
		return null;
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

	public HashMap<String, User> getUsers() {
		return users;
	}
}