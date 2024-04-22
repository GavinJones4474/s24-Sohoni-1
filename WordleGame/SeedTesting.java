package WordleGame;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

public class SeedTesting {
    private static String correctWord;
    private static int wordLength;
    private static ArrayList<String> words;
    private static ArrayList<Boolean> correct;
    private static final String FILEPATH = "Resources/testOutput.txt";
    private static final File file = new File(FILEPATH);
    private static String wordsFile = System.getProperty("java.class.path");

    private static final String GREENSQUARE = "\uD83D\uDFE9";
    private static final String YELLOWSQUARE = "\uD83D\uDFE8";
    private static final String GRAYSQUARE = "⬜";
    private static int numGuesses;

    public static void main(String[] args) throws IOException {
        wordsFile = wordsFile.substring(0,wordsFile.indexOf("s24-sohoni-1")) + "s24-sohoni-1/Resources/testingFile.txt";
        setWords(wordsFile);
        testWords(words);
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        }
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
                    if (words.size() < 6) {
                        words.add(line.toLowerCase());
                    }
                } else {
                    line = reader.toString();
                }
            }
            if (words.contains(correctWord)) {
                int position = words.indexOf(correctWord);
                words.subList(position + 1, words.size()).clear();
                numGuesses = words.size();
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
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            if (words.contains(correctWord)) {
                writer.write(numGuesses + "/6");
                writer.newLine();
            } else {
                writer.write("X/6");
                writer.newLine();
            }
            writer.write("Correct Word: " + correctWord);
            writer.newLine();
            for (String word : words) {
                if (word.equals(correctWord)) {
                    correct.add(true);
                } else {
                    correct.add(false);
                }
                String colors = determineWordColors(word);
                StringBuilder modifiedWord = new StringBuilder();
                for (int i = 0; i < word.length(); i++) {
                    char color = colors.charAt(i);
                    if (color == '+') {
                        modifiedWord.append(GREENSQUARE);
                    } else if (color == '-') {
                        modifiedWord.append(YELLOWSQUARE);
                    } else {
                        modifiedWord.append(GRAYSQUARE);
                    }
                }
                writer.write(modifiedWord + " " + word);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    private static String determineWordColors(String word){
        char[] target = correctWord.toCharArray();
        char[] result = word.toCharArray();
        char[] wordArray = word.toCharArray();
        for (int i=0; i<word.length(); ++i){
            if (target[i]==wordArray[i]) {
                wordArray[i] = '_';
                target[i] = '_';
                result[i] = '+';
            } else result[i] = ' ';
        }
        for (int i=0; i<word.length(); ++i){
            int index = String.copyValueOf(target).indexOf(wordArray[i]);
            if (wordArray[i]!='_' && index!=-1){
                result[i] = '-';
                target[index] = '_';
            }
        }
        return String.copyValueOf(result);
    }
}