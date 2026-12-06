
import java.util.*;

public class Statistics {

    public int characterCount;
    public int characterCountWithoutSpaces;
    public int wordCount;
    public int uniqueWordCount;
    public int numericTokenCount;
    public int sentenceCount;
    public int totalSyllables;

    public double averageWordLength;
    public double averageSentenceLength;
    public double fleschScore;
    public double gradeLevel;
    public double typeTokenRatio;

    public String longestWord = "";
    public String shortestWord = "";

    public List<String> words = new ArrayList<>();
    public List<String> sentences = new ArrayList<>();

    public Map<String, Integer> wordFrequency = new LinkedHashMap<>();
    public Map<String, Integer> keywordFrequency = new LinkedHashMap<>();
    public Map<String, Integer> twoGrams = new LinkedHashMap<>();
    public Map<String, Integer> threeGrams = new LinkedHashMap<>();

    public List<String> positiveSignals = new ArrayList<>();
    public List<String> negativeSignals = new ArrayList<>();

    public int sentimentScore;
    public String sentimentResult = "NEUTRAL";
}
