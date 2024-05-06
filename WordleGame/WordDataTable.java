package WordleGame;

import java.net.URL;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Objects;
import java.util.Scanner;

/**
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:12:00 PM
 */
public class WordDataTable {

	public static final int[] BASE_LETTER_DIFFICULTIES = {1,3,2,2,1,3,2,2,1,4,3,1,2,1,1,2,5,1,1,1,1,4,3,4,3,5};
	public HashMap<Character, Integer> letterGuessCounts = new HashMap<>();// Tracks frequency of each letter 'a' to 'z'.
	public HashMap<String, Integer> wordGuessCounts = new HashMap<>();// Tracks the number of guesses for each word.
	public Integer wordLength;
	private ArrayList<String> words;
	private final Controller m_controller;

	public WordDataTable(Controller controller) {
		m_controller = controller;
	}

	public String getRandomWord() {
		String correctWord = words.get((int) (Math.random() * words.size()));
		wordLength = correctWord.length();
		return correctWord;
	}

	public String getChallengingWord() {
		String output;
		if (!words.isEmpty() && !letterGuessCounts.isEmpty()) {
			output = words.get(0);
			int outputWordDifficulty = estimateWordDifficulty(output);
			for (String word : words){
				int currentWordDifficulty = estimateWordDifficulty(word);
				if (currentWordDifficulty<outputWordDifficulty || currentWordDifficulty==outputWordDifficulty && Math.random()<.5) {
					output = word;
					outputWordDifficulty = currentWordDifficulty;
				}
			}
		} else output = getRandomWord();
		System.out.println(output);
		if (wordGuessCounts.containsKey(output)) wordGuessCounts.put(output, wordGuessCounts.get(output)+1); else wordGuessCounts.put(output, 1);
		return output;
	}

	public int estimateWordDifficulty(String word) {
		int value = 6*wordLength;
		if (wordGuessCounts.containsKey(word)) value = 20*wordGuessCounts.get(word);
		for (int i=0; i<word.length(); ++i){
			char c = word.charAt(i);
			if (letterGuessCounts.containsKey(c)) value += letterGuessCounts.get(c);
			if (word.substring(0,i).contains(String.valueOf(c))) value--;
			value -= BASE_LETTER_DIFFICULTIES[c-'a'];
		}
		return value;
	}

	public void guessWord(String word) {
		if (wordGuessCounts.containsKey(word)) wordGuessCounts.put(word, wordGuessCounts.get(word)+1);
		else wordGuessCounts.put(word, 1);
		for (char c : word.toCharArray()){
			if (letterGuessCounts.containsKey(c)) letterGuessCounts.put(c, letterGuessCounts.get(c)+1);
			else letterGuessCounts.put(c, 1);
		}
	}

	public void addUserGuesses(User u) {
		for (String word : u.guessedWords.keySet()) {
			wordGuessCounts.put(word, u.guessedWords.get(word));
		}
		for (int i=0; i<26; i++) {
			letterGuessCounts.put((char) ('a'+i), u.guessedLetters[i]);
		}
	}

	/**
	 * Reads words from a file within the classpath, updating the list of words.
	 *
	 * @param fileName The classpath to the file to read from.
	 */
	public void updateFromFile(URL fileName) {
		words = new ArrayList<>();
		// The path should be relative to the project root if running from an IDE like IntelliJ
		try (Scanner reader = new Scanner(fileName.openStream())) {
			String line;
			while (reader.hasNextLine()) {
				line = reader.nextLine().trim();
				wordLength = line.length();
				if (!line.isEmpty() && !line.contains(" ")) {
					words.add(line.toLowerCase());
				} else {
					throw new Exception("Bad file type");
				}
			}
		} catch (IOException e) {
			System.err.println("Error reading from file: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			URL wordsFile = Objects.requireNonNull(getClass().getResource("/Resources/WordlePossibleAnswerList.txt"));
			updateFromFile(wordsFile);
		}
	}

	public ArrayList<String> getWords() {
		return words;
	}
}