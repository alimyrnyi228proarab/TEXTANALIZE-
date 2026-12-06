
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        try {
            System.out.println("===== TEXT ANALYZER =====");

            System.out.print(
                    "Enter text file path "
                            + "(default: input/article_input.txt): "
            );

            String filePath = scanner.nextLine().trim();

            if (filePath.isEmpty()) {
                filePath = "input/article_input.txt";
            }

            String text = FileHandler.readFile(filePath);

            Set<String> stopwords =
                    FileHandler.loadWordList(
                            "resources/stopwords.txt"
                    );

            Set<String> positiveWords =
                    FileHandler.loadWordList(
                            "resources/positive.txt"
                    );

            Set<String> negativeWords =
                    FileHandler.loadWordList(
                            "resources/negative.txt"
                    );

            Statistics stats = TextAnalyzer.analyze(
                    text,
                    stopwords,
                    positiveWords,
                    negativeWords
            );

            boolean running = true;

            while (running) {

                System.out.println("\n===== MENU =====");
                System.out.println("1. Total word count");
                System.out.println("2. Unique word count");
                System.out.println("3. Average word length");
                System.out.println("4. Sentence count");
                System.out.println("5. Most frequent words");
                System.out.println("6. Longest word");
                System.out.println("7. Shortest word");
                System.out.println("8. Complete text analysis report");
                System.out.println("9. KWIC search");
                System.out.println("0. Exit");

                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {

                    case "1":
                        System.out.println(
                                "Total words: " + stats.wordCount
                        );
                        break;

                    case "2":
                        System.out.println(
                                "Unique words: " + stats.uniqueWordCount
                        );
                        break;

                    case "3":
                        System.out.printf(
                                Locale.US,
                                "Average word length: %.2f%n",
                                stats.averageWordLength
                        );
                        break;

                    case "4":
                        System.out.println(
                                "Sentence count: " + stats.sentenceCount
                        );
                        break;

                    case "5":
                        System.out.println("Most frequent words:");

                        printMap(
                                TextAnalyzer.getTopKeywords(
                                        stats.words, stopwords
                                )
                        );
                        break;

                    case "6":
                        System.out.println(
                                "Longest word: " + stats.longestWord
                        );
                        break;

                    case "7":
                        System.out.println(
                                "Shortest word: " + stats.shortestWord
                        );
                        break;

                    case "8":
                        String report = createReport(
                                stats,
                                Path.of(filePath).getFileName().toString()
                        );

                        System.out.println(report);

                        FileHandler.writeFile(
                                "analysis_report.txt",
                                report
                        );

                        System.out.println(
                                "\nReport saved to analysis_report.txt"
                        );
                        break;

                    case "9":
                        System.out.print("Enter target word: ");

                        String target = scanner.nextLine().trim();

                        List<String> contexts =
                                TextAnalyzer.generateKWIC(
                                        stats.words, target
                                );

                        if (contexts.isEmpty()) {
                            System.out.println(
                                    "Word not found."
                            );
                        } else {
                            System.out.println("KWIC results:");

                            for (String context : contexts) {
                                System.out.println(context);
                            }
                        }
                        break;

                    case "0":
                        running = false;
                        System.out.println("Goodbye!");
                        break;

                    default:
                        System.out.println(
                                "Invalid option. Please try again."
                        );
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "File error: " + e.getMessage()
            );

        } catch (Exception e) {

            System.out.println(
                    "Unexpected error: " + e.getMessage()
            );
        }

        scanner.close();
    }

    private static void printMap(
            Map<String, Integer> map) {

        int count = 0;

        for (Map.Entry<String, Integer> entry
                : map.entrySet()) {

            System.out.println(
                    entry.getKey() + " (" + entry.getValue() + ")"
            );

            count++;

            if (count == 10) {
                break;
            }
        }

        if (count == 0) {
            System.out.println("No results.");
        }
    }

    private static String createReport(
            Statistics stats, String sourceFile) {

        StringBuilder report = new StringBuilder();

        report.append("=== TEXT ANALYSIS REPORT ===\n\n");

        report.append("Source File: ")
                .append(sourceFile).append("\n\n");

        report.append("--- 1. STRUCTURAL METRICS ---\n\n");

        report.append(String.format(
                Locale.US,
                "Characters (with spaces): %d%n",
                stats.characterCount
        ));

        report.append(String.format(
                Locale.US,
                "Characters (no spaces): %d%n",
                stats.characterCountWithoutSpaces
        ));

        report.append(String.format(
                Locale.US,
                "Alphabetic Words: %d%n",
                stats.wordCount
        ));

        report.append(String.format(
                Locale.US,
                "Numeric Tokens: %d%n",
                stats.numericTokenCount
        ));

        report.append(String.format(
                Locale.US,
                "Sentences: %d%n",
                stats.sentenceCount
        ));

        report.append(String.format(
                Locale.US,
                "Avg. Sentence Length: %.2f words%n",
                stats.averageSentenceLength
        ));

        report.append("\n--- 2. READABILITY & VOCABULARY ---\n\n");

        report.append(String.format(
                Locale.US,
                "Estimated Syllables: %d%n",
                stats.totalSyllables
        ));

        report.append(String.format(
                Locale.US,
                "Flesch Reading Ease: %.2f / 100%n",
                stats.fleschScore
        ));

        report.append(String.format(
                Locale.US,
                "Flesch-Kincaid Grade: %.2f%n",
                stats.gradeLevel
        ));

        report.append(String.format(
                Locale.US,
                "Unique Words: %d%n",
                stats.uniqueWordCount
        ));

        report.append(String.format(
                Locale.US,
                "Vocabulary Richness (TTR): %.2f%%%n",
                stats.typeTokenRatio
        ));

        report.append("\n--- 3. TOP KEYWORDS & PHRASES ---\n\n");

        report.append("Top Keywords: ")
                .append(formatMap(stats.keywordFrequency, 5))
                .append("\n");

        report.append("Top 2-Grams: ")
                .append(formatMap(stats.twoGrams, 5))
                .append("\n");

        report.append("Top 3-Grams: ")
                .append(formatMap(stats.threeGrams, 5))
                .append("\n");

        report.append("\n--- 4. SENTIMENT & TONE ANALYSIS ---\n\n");

        report.append("Positive Signals: ")
                .append(formatSignals(stats.positiveSignals))
                .append("\n");

        report.append("Negative Signals: ")
                .append(formatSignals(stats.negativeSignals))
                .append("\n");

        report.append("Net Sentiment Score: ")
                .append(stats.sentimentScore > 0 ? "+" : "")
                .append(stats.sentimentScore)
                .append(" (")
                .append(stats.sentimentResult)
                .append(")\n");

        return report.toString();
    }

    private static String formatMap(
            Map<String, Integer> map, int limit) {

        if (map.isEmpty()) {
            return "None";
        }

        List<String> results = new ArrayList<>();

        int count = 0;

        for (Map.Entry<String, Integer> entry
                : map.entrySet()) {

            results.add(
                    "\"" + entry.getKey() + "\" ("
                            + entry.getValue() + ")"
            );

            count++;

            if (count >= limit) {
                break;
            }
        }

        return String.join(", ", results);
    }

    private static String formatSignals(
            List<String> signals) {

        if (signals.isEmpty()) {
            return "None";
        }

        return String.join(", ", signals);
    }
}
