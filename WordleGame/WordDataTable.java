package WordleGame;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:12:00 PM
 */
public class WordDataTable {
	
	public static HashMap<Character, Integer> letterGuessCounts; // Tracks frequency of each letter
	// 'a' to 'z'.
	public static HashMap<String, Integer> wordGuessCounts; // Tracks the number of guesses for
	// each word.
	public static Integer wordLength = 5;
	public static ArrayList<String> words;
	
	public WordDataTable() {
		letterGuessCounts = new HashMap<>(); // Initialize for 26 letters of the alphabet.
		wordGuessCounts = new HashMap<>();
		words = new ArrayList<>();
		updateFromFile("WordleGame/WordlePossibleAnswerList.txt");
	}
	
	/**
	 * Reads words from a file, updating the letter and word guess counts.
	 * @param fileName The name of the file to read from.
	 */
	public void updateFromFile(String fileName) {
		try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
			String line;
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (!line.isEmpty()) {
					// Update word list and word length.
					words.add(line);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public boolean contains(String word) {
		return words.contains(word);
	}

	public String getRandomWord() {
		return words.get((int) (Math.random()*words.size()));
	}
}