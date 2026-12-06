
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextAnalyzer {

    private static final Set<String> ABBREVIATIONS = Set.of(
            "dr.", "mr.", "mrs.", "ms.", "prof.",
            "e.g.", "i.e.", "u.s."
    );

    private static final Set<String> NEGATIONS = Set.of(
            "not", "never", "no", "hardly"
    );

    public static Statistics analyze(
            String text,
            Set<String> stopwords,
            Set<String> positiveWords,
            Set<String> negativeWords) {

        Statistics stats = new Statistics();

        stats.characterCount = text.length();
        stats.characterCountWithoutSpaces =
                text.replaceAll("\\s", "").length();

        stats.words = tokenizeWords(text);
        stats.wordCount = stats.words.size();

        stats.sentences = splitSentences(text);
        stats.sentenceCount = stats.sentences.size();

        stats.uniqueWordCount =
                new HashSet<>(stats.words).size();

        stats.numericTokenCount =
                extractNumericTokens(text).size();

        stats.totalSyllables = 0;

        for (String word : stats.words) {
            stats.totalSyllables += countSyllables(word);
        }

        stats.averageWordLength = calculateAverageWordLength(stats.words);

        stats.averageSentenceLength =
                stats.sentenceCount == 0 ? 0 :
                        (double) stats.wordCount / stats.sentenceCount;

        stats.fleschScore = calculateFleschScore(
                stats.wordCount,
                stats.sentenceCount,
                stats.totalSyllables
        );

        stats.gradeLevel = calculateGradeLevel(
                stats.wordCount,
                stats.sentenceCount,
                stats.totalSyllables
        );

        stats.typeTokenRatio = calculateTTR(
                stats.uniqueWordCount,
                stats.wordCount
        );

        stats.longestWord = findLongestWord(stats.words);
        stats.shortestWord = findShortestWord(stats.words);

        stats.wordFrequency = getWordFrequency(stats.words);

        stats.keywordFrequency = getTopKeywords(
                stats.words, stopwords
        );

        stats.twoGrams = extractNGrams(stats.words, 2);
        stats.threeGrams = extractNGrams(stats.words, 3);

        analyzeSentiment(
                stats, positiveWords, negativeWords
        );

        return stats;
    }

    // Converts text into individual words.
    public static List<String> tokenizeWords(String text) {

        List<String> words = new ArrayList<>();

        Pattern pattern = Pattern.compile(
                "[a-zA-Z]+(?:['’-][a-zA-Z]+)*"
        );

        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            words.add(matcher.group());
        }

        return words;
    }

    // Finds decimal and integer numbers.
    public static List<String> extractNumericTokens(String text) {

        List<String> numbers = new ArrayList<>();

        Matcher matcher = Pattern.compile(
                "\\b\\d+(?:\\.\\d+)?\\b"
        ).matcher(text);

        while (matcher.find()) {
            numbers.add(matcher.group());
        }

        return numbers;
    }

    // Splits text into sentences while protecting abbreviations.
    public static List<String> splitSentences(String text) {

        String protectedText = text;

        String marker = "\uE000";

        // Protect common abbreviations.
        for (String abbreviation : ABBREVIATIONS) {
            String escaped = Pattern.quote(abbreviation);

            Pattern pattern = Pattern.compile(
                    escaped, Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(protectedText);

            StringBuffer buffer = new StringBuffer();

            while (matcher.find()) {
                String value = matcher.group()
                        .replace(".", marker);

                matcher.appendReplacement(
                        buffer, Matcher.quoteReplacement(value)
                );
            }

            matcher.appendTail(buffer);
            protectedText = buffer.toString();
        }

        // Protect decimal points.
        protectedText = protectedText.replaceAll(
                "(\\d)\\.(\\d)", "$1" + marker + "$2"
        );

        // Treat an ellipsis as one sentence-ending mark.
        protectedText = protectedText.replace("...", ".");

        List<String> sentences = new ArrayList<>();

        String[] parts = protectedText.split(
                "(?<=[.!?])\\s+"
        );

        for (String part : parts) {
            String sentence = part.replace(marker, ".").trim();

            if (!sentence.isEmpty()) {
                sentences.add(sentence);
            }
        }

        return sentences;
    }

    // Estimates syllables using groups of vowels.
    public static int countSyllables(String word) {

        String cleaned = word.toLowerCase()
                .replaceAll("[^a-z]", "");

        if (cleaned.isEmpty()) {
            return 0;
        }

        int syllables = 0;
        boolean previousWasVowel = false;

        for (int i = 0; i < cleaned.length(); i++) {

            char current = cleaned.charAt(i);

            boolean isVowel =
                    "aeiouy".indexOf(current) >= 0;

            if (isVowel && !previousWasVowel) {
                syllables++;
            }

            previousWasVowel = isVowel;
        }

        // Remove silent final E, except words ending in LE.
        if (cleaned.endsWith("e")
                && !cleaned.endsWith("le")
                && syllables > 1) {
            syllables--;
        }

        return Math.max(1, syllables);
    }

    public static double calculateFleschScore(
            int words, int sentences, int syllables) {

        if (words == 0 || sentences == 0) {
            return 0;
        }

        return 206.835
                - 1.015 * ((double) words / sentences)
                - 84.6 * ((double) syllables / words);
    }

    public static double calculateGradeLevel(
            int words, int sentences, int syllables) {

        if (words == 0 || sentences == 0) {
            return 0;
        }

        return 0.39 * ((double) words / sentences)
                + 11.8 * ((double) syllables / words)
                - 15.59;
    }

    public static double calculateTTR(int uniqueWords, int totalWords) {

        if (totalWords == 0) {
            return 0;
        }

        return (double) uniqueWords / totalWords * 100;
    }

    public static double calculateAverageWordLength(
            List<String> words) {

        if (words.isEmpty()) {
            return 0;
        }

        int totalLength = 0;

        for (String word : words) {
            totalLength += word.length();
        }

        return (double) totalLength / words.size();
    }

    public static Map<String, Integer> getWordFrequency(
            List<String> words) {

        Map<String, Integer> frequency = new LinkedHashMap<>();

        for (String word : words) {
            String normalized = word.toLowerCase();

            frequency.put(
                    normalized,
                    frequency.getOrDefault(normalized, 0) + 1
            );
        }

        return frequency;
    }

    public static Map<String, Integer> getTopKeywords(
            List<String> words, Set<String> stopwords) {

        Map<String, Integer> keywords = new LinkedHashMap<>();

        for (String word : words) {

            String normalized = word.toLowerCase();

            if (!stopwords.contains(normalized)
                    && !ABBREVIATIONS.contains(normalized + ".")
                    && normalized.length() > 1) {

                keywords.put(
                        normalized,
                        keywords.getOrDefault(normalized, 0) + 1
                );
            }
        }

        return sortByFrequency(keywords);
    }

    // Extracts repeated sequences of two or three words.
    public static Map<String, Integer> extractNGrams(
            List<String> words, int n) {

        Map<String, Integer> grams = new LinkedHashMap<>();

        if (n < 1 || words.size() < n) {
            return grams;
        }

        for (int i = 0; i <= words.size() - n; i++) {

            List<String> phrase = new ArrayList<>();

            for (int j = 0; j < n; j++) {
                phrase.add(words.get(i + j).toLowerCase());
            }

            String ngram = String.join(" ", phrase);

            grams.put(
                    ngram,
                    grams.getOrDefault(ngram, 0) + 1
            );
        }

        grams.entrySet().removeIf(
                entry -> entry.getValue() < 2
        );

        return sortByFrequency(grams);
    }

    private static Map<String, Integer> sortByFrequency(
            Map<String, Integer> source) {

        List<Map.Entry<String, Integer>> entries =
                new ArrayList<>(source.entrySet());

        entries.sort(
                (a, b) -> Integer.compare(
                        b.getValue(), a.getValue()
                )
        );

        Map<String, Integer> sorted = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : entries) {
            sorted.put(entry.getKey(), entry.getValue());
        }

        return sorted;
    }

    public static String findLongestWord(List<String> words) {

        String longest = "";

        for (String word : words) {
            if (word.length() > longest.length()) {
                longest = word;
            }
        }

        return longest;
    }

    public static String findShortestWord(List<String> words) {

        String shortest = "";

        for (String word : words) {
            if (shortest.isEmpty()
                    || word.length() < shortest.length()) {
                shortest = word;
            }
        }

        return shortest;
    }

    // Sentiment analysis with a two-word look-behind window.
    public static void analyzeSentiment(
            Statistics stats,
            Set<String> positiveWords,
            Set<String> negativeWords) {

        int score = 0;

        List<String> words = stats.words;

        for (int i = 0; i < words.size(); i++) {

            String word = words.get(i).toLowerCase();

            boolean positive = positiveWords.contains(word);
            boolean negative = negativeWords.contains(word);

            if (!positive && !negative) {
                continue;
            }

            boolean negated = false;

            for (int j = Math.max(0, i - 2); j < i; j++) {

                if (NEGATIONS.contains(
                        words.get(j).toLowerCase())) {
                    negated = true;
                    break;
                }
            }

            int polarity = positive ? 1 : -1;

            if (negated) {
                polarity *= -1;
            }

            score += polarity;

            String signal = word
                    + " (" + (polarity > 0 ? "+1" : "-1")
                    + (negated ? ", negated)" : ")");

            if (polarity > 0) {
                stats.positiveSignals.add(signal);
            } else {
                stats.negativeSignals.add(signal);
            }
        }

        stats.sentimentScore = score;

        if (score > 0) {
            stats.sentimentResult = "POSITIVE";
        } else if (score < 0) {
            stats.sentimentResult = "NEGATIVE";
        } else {
            stats.sentimentResult = "NEUTRAL";
        }
    }

    // Finds a word and displays four surrounding words.
    public static List<String> generateKWIC(
            List<String> words, String target) {

        List<String> results = new ArrayList<>();

        for (int i = 0; i < words.size(); i++) {

            if (words.get(i).equalsIgnoreCase(target)) {

                int start = Math.max(0, i - 4);
                int end = Math.min(words.size(), i + 5);

                String context = String.join(
                        " ", words.subList(start, end)
                );

                results.add(context);
            }
        }

        return results;
    }
}
