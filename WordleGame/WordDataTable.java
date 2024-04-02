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

	public HashMap<Character, Integer> letterGuessCounts = new HashMap<>(); // Tracks frequency of each
	// letter
	// 'a' to 'z'.
	public HashMap<String, Integer> wordGuessCounts = new HashMap<>(); // Tracks the number of guesses
	// for
	// each word.
	public Integer wordLength;
	public ArrayList<String> words;
	private Controller controller;

	public WordDataTable(Controller controller) {
		this.controller = controller;
	}

	public String getRandomWord() {
		String correctWord = words.get((int) (Math.random() * words.size()));
		System.out.println(correctWord);
		wordLength = correctWord.length();
		return correctWord;
	}

	/**
	 * Reads words from a file within the classpath, updating the list of words.
	 *
	 * @param fileName The classpath to the file to read from.
	 */
	public void updateFromFile(String fileName) {
		words = new ArrayList<>();
		// The path should be relative to the project root if running from an IDE like IntelliJ.
		// If the file is in the same package as the WordDataTable class, you could also use
		// `WordDataTable.class.getProtectionDomain().getCodeSource().getLocation().getPath()`
		// to get the path to the compiled .class files and then append the file name to it.
		words.clear();
		//String pathToFile = System.getProperty("user.dir") + "/Resources/" + fileName;
			try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
				String line;
				while ((line = reader.readLine()) != null) {
					line = line.trim();
					if (wordLength == null) {
						wordLength = line.length();
					}
					if (!line.isEmpty() && !line.contains(" ")) {
						words.add(line.toLowerCase());
					} else {
						throw new Exception("Bad file type");
					}
				}
				if (wordLength == 7) {
					controller.changeTo7();
				} else {
					controller.changeTo5();
				}
			} catch (IOException e) {
				System.err.println("Error reading from file: " + e.getMessage());
				e.printStackTrace();
			} catch (Exception e) {
				//System.out.println("Bad file type");
				System.out.println(e.getMessage());
				String wordsFile = System.getProperty("java.class.path");
				wordsFile = wordsFile.substring(0,wordsFile.indexOf("s24-sohoni-1")) + "s24-sohoni-1/Resources/WordlePossibleAnswerList.txt";
				updateFromFile(wordsFile);
			}
		}

		public ArrayList<String> showWords () {
			return words;
		}

}