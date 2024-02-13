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
	
	private long[] letterGuessCounts; // Tracks frequency of each letter 'a' to 'z'.
	private HashMap<String, Integer> wordGuessCounts; // Tracks the number of guesses for each word.
	private Integer wordLength;
	private ArrayList<String> words;
	
	public WordDataTable() {
		this.letterGuessCounts = new long[26]; // Initialize for 26 letters of the alphabet.
		this.wordGuessCounts = new HashMap<>();
		this.words = new ArrayList<>();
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
					wordLength = line.length(); // Update wordLength to the current word's length.
					
					// Update wordGuessCounts.
					wordGuessCounts.put(line, wordGuessCounts.getOrDefault(line, 0) + 1);
					
					// Update letterGuessCounts.
					for (char c : line.toCharArray()) {
						if (Character.isLetter(c)) {
							int index = Character.toLowerCase(c) - 'a';
							if (index >= 0 && index < letterGuessCounts.length) {
								letterGuessCounts[index]++;
							}
						}
					}
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public boolean contains(String word) {
		return false;
	}

}