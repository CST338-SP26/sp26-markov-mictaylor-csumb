import java.util.ArrayList;
import java.util.Random;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Scanner;
/**
 * Title: Markov Text Generator
 * Abstract:
 * This class reads words from a text file and stores them in a HashMap.
 * Each word is mapped to a list of words that can follow it.
 * The class then generates random sentences using this data.
 * Author: Michael Taylor
 * Date: 2026
 */
public class Markov
{
    /** Special key used for words that begin a sentence. */
    private static final String BEGINS_SENTENCE = "__$";

    /** Punctuation marks used to detect the end of a sentence. */
    private static final String PUNCTUATION_MARKS = ".,!?$";

    /** Stores each word and the list of words that can follow it. */
    private final HashMap<String, ArrayList<String>> words;

    /** Stores the previous word read from the file. */
    private String prevWord;

    /** Random object used to choose words. */
    private final Random random;

    /**
     * Constructor initializes the HashMap and starting state.
     */
    public Markov()
    {
        words = new HashMap<>();
        words.put(BEGINS_SENTENCE, new ArrayList<>());
        prevWord = BEGINS_SENTENCE;
        random = new Random();
    }

    /**
     * Returns the HashMap of words.
     *
     * @return the HashMap storing word transitions
     */
    public HashMap<String, ArrayList<String>> getWords() {
        return words;
    }

    /**
     * Reads a file and processes each line.
     *
     * @param filename this is the name of the file
     */
    public void addFromFile(String filename)
    {
        try {
            Scanner input = new Scanner(new File(filename));

            while (input.hasNextLine())
            {
                String line = input.nextLine();
                addLine(line);
            }

            input.close();
        } catch (FileNotFoundException e)
        {
            System.out.println("Error: could not open file " + filename);
        }
    }

    /**
     * This processes a line of text into words.
     *
     * @param line the line to process
     */
    public void addLine(String line)
    {
        if (line == null)
        {
            return;
        }

        line = line.trim();

        if (line.isEmpty())
        {
            return;
        }

        String[] lineWords = line.split("\\s+");

        for (String word : lineWords)
        {
            addWord(word);
        }
    }

    /**
     * Adds a word to the Markov structure.
     *
     * @param word the word to add
     */
    public void addWord(String word)
    {
        if (word == null || word.isEmpty())
        {
            return;
        }
        if (endsWithPunctuation(prevWord))
        {
            words.get(BEGINS_SENTENCE).add(word);
        } else {
            if (!words.containsKey(prevWord))
            {
                words.put(prevWord, new ArrayList<>());
            }
            words.get(prevWord).add(word);
        }

        if (!words.containsKey(word))
        {
            words.put(word, new ArrayList<>());
        }
        prevWord = word;
    }

    /**
     * Generates a random sentence.
     * @return generated sentence
     */
    public String getSentence() {
        if (!words.containsKey(BEGINS_SENTENCE) || words.get(BEGINS_SENTENCE).isEmpty())
        {
            return "";
        }
        String currentWord = randomWord(BEGINS_SENTENCE);
        String sentence = currentWord;
        while (!endsWithPunctuation(currentWord))
        {
            currentWord = randomWord(currentWord);

            if (currentWord.isEmpty())
            {
                break;
            }
            sentence += " " + currentWord;
        }

        return sentence;
    }

    /**
     * Returns a random word from the list.
     * @param word the key
     * @return random word
     */
    public String randomWord(String word)
    {
        if (!words.containsKey(word))
        {
            return "";
        }
        ArrayList<String> nextWords = words.get(word);

        if (nextWords == null || nextWords.isEmpty())
        {
            return "";
        }
        int index = random.nextInt(nextWords.size());
        return nextWords.get(index);
    }

    /**
     * Checks if a word ends with punctuation.
     *
     * @param word word to check
     * @return true if ends with punctuation
     */
    public static boolean endsWithPunctuation(String word)
    {
        try {
            if (word == null || word.isEmpty())
            {
                return false;
            }

            char lastChar = word.charAt(word.length() - 1);
            return PUNCTUATION_MARKS.indexOf(lastChar) >= 0;

        } catch (Exception e)
        {
            System.out.println("Error checking punctuation.");
            return false;
        }
    }

    /**
     * Converts HashMap to string.
     * @return string representation
     */
    public String toString() {
        return words.toString();
    }

    /*
     * Final cleanup commit
     */
}