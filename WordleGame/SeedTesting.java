package WordleGame;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class SeedTesting {
    private static String correctWord;
    private static int wordLength;
    private static ArrayList<String> words;
    private static ArrayList<Boolean> correct;
    private static Controller controller;
    private static GameDriver gameDriver;

    public SeedTesting(Controller controller) throws IOException {
        gameDriver = controller.m_GameDriver;
    }

    private static void setWords(String fileName){
        words = new ArrayList<>();
        words.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            correctWord = reader.readLine();
            wordLength = correctWord.length();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.contains(" ") && line.length() == wordLength) {
                    words.add(line.toLowerCase());
                } else {
                    line = reader.toString();
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading from file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void testWords(ArrayList<String> words) throws IOException {
        correct = new ArrayList<>();
        for (String word : words) {
            correct.add(gameDriver.guessWord(word));
        }
    }

    public static void main(String[] args) throws IOException {
        String wordsFile = System.getProperty("java.class.path");
        wordsFile = wordsFile.substring(0,wordsFile.indexOf("s24-sohoni-1")) + "s24-sohoni-1/Resources/testingFile.txt";
        setWords(wordsFile);
        testWords(words);
        System.out.println(correctWord);
        System.out.println(words);
        System.out.println(correct);
    }
}
