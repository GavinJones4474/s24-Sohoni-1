package WordleGame;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Objects;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:12:00 PM
 */
public class WordDataTable {
	
	public static HashMap<Character, Integer> letterGuessCounts = new HashMap<>(); // Tracks frequency of each
	// letter
	// 'a' to 'z'.
	public static HashMap<String, Integer> wordGuessCounts = new HashMap<>(); // Tracks the number of guesses
	// for
	// each word.
	public static Integer wordLength = 5;
	public static ArrayList<String> words = new ArrayList<>();
	
	public WordDataTable() {
		letterGuessCounts = new HashMap<>();
		wordGuessCounts = new HashMap<>();
		words = new ArrayList<>();
		updateFromFile("WordleGame/WordlePossibleAnswerList.txt");
	}
	
	public static String getRandomWord() {
		String correctWord = words.get((int) (Math.random() * words.size()));
		System.out.println(correctWord);
		return correctWord;
	}
	
	/**
	 * Reads words from a file within the classpath, updating the list of words.
	 * @param fileName The classpath to the file to read from.
	 */
	public static void updateFromFile(String fileName) {
		// The path should be relative to the project root if running from an IDE like IntelliJ.
		// If the file is in the same package as the WordDataTable class, you could also use
		// `WordDataTable.class.getProtectionDomain().getCodeSource().getLocation().getPath()`
		// to get the path to the compiled .class files and then append the file name to it.
		String pathToFile = System.getProperty("user.dir") + "/WordleGame/" + fileName;
		try (BufferedReader reader = new BufferedReader(new FileReader(pathToFile))) {
			String line;
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (!line.isEmpty()) {
					words.add(line);
				}
			}
		} catch (IOException e) {
			System.err.println("Error reading from file: " + e.getMessage());
			e.printStackTrace();
		}
	}
	
	
	public boolean contains(String word) {
		return words.contains(word);
	}
}