
# Text Analyzer

## 1. Project Description

Text Analyzer is a Java application that analyzes text files and provides detailed information about their content.

The program calculates text statistics, readability scores, vocabulary richness, keyword frequency, repeated phrases, and sentiment.

It also provides a simple menu that allows users to choose different analysis options.

## 2. Technologies Used

- Java
- Java Collections Framework
- Regular Expressions (Regex)
- File Handling (Java NIO)
- StringBuilder

## 3. Project Structure

```text
TEXTanalyze/
│
├── src/
│   ├── Main.java
│   ├── TextAnalyzer.java
│   ├── Statistics.java
│   └── FileHandler.java
│
├── input/
│   └── article_input.txt
│
├── resources/
│   ├── stopwords.txt
│   ├── positive.txt
│   └── negative.txt
│
├── out/
│
└── analysis_report.txt
```

## 4. Main Features

### Text Statistics
- Total character count
- Character count without spaces
- Total word count
- Unique word count
- Numeric token count
- Sentence count
- Average word length
- Average sentence length
- Longest and shortest words

### Readability Analysis
- Estimated syllable count
- Flesch Reading Ease score
- Flesch-Kincaid Grade Level

### Vocabulary Analysis
- Type-Token Ratio (TTR)
- Most frequent keywords
- Repeated two-word phrases (2-grams)
- Repeated three-word phrases (3-grams)

### Sentiment Analysis
- Positive word detection
- Negative word detection
- Negation detection
- Final sentiment score
- Positive, negative, or neutral result

### KWIC Search
KWIC (Keyword in Context) searches for a specific word and displays up to four surrounding words before and after it.

## 5. How to Run the Project

### Requirements

- Java Development Kit (JDK)
- Command Prompt or Terminal
- A text editor or Java IDE

### Step 1: Open the Project Folder

Open the terminal in the main project directory.

### Step 2: Compile the Java Files

Run the following command:

```bash
javac -encoding UTF-8 -d out src/*.java
```

### Step 3: Run the Application

Run:

```bash
java -cp out Main
```

### Step 4: Enter the Input File Path

When the program starts, enter the path to your text file.

Default path:

```text
input/article_input.txt
```

Press Enter to use the default file.

## 6. Application Menu

The application provides the following options:

| Option | Function |
|---|---|
| 1 | Total word count |
| 2 | Unique word count |
| 3 | Average word length |
| 4 | Sentence count |
| 5 | Most frequent words |
| 6 | Longest word |
| 7 | Shortest word |
| 8 | Complete text analysis report |
| 9 | KWIC search |
| 0 | Exit |

## 7. Resource Files

The project uses three dictionary files:

- `stopwords.txt` — contains common words excluded from keyword analysis.
- `positive.txt` — contains positive sentiment words.
- `negative.txt` — contains negative sentiment words.

These files are stored in the `resources` directory.

## 8. Output

The program displays analysis results in the terminal.

When option 8 is selected, it also generates:

```text
analysis_report.txt
```

The report contains structural metrics, readability scores, keywords, repeated phrases, and sentiment analysis results.

## 9. Important Algorithms

- Regular expressions for word and number extraction.
- Sentence segmentation with abbreviation protection.
- Heuristic syllable counting.
- Flesch Reading Ease formula.
- Flesch-Kincaid Grade Level formula.
- Type-Token Ratio calculation.
- Word frequency counting and sorting.
- N-gram extraction.
- Negation-aware sentiment analysis.
- Keyword in Context (KWIC) search.

## 10. Limitations

- Syllable counting is an approximation based on vowel groups.
- Sentence segmentation protects selected abbreviations but may not handle every punctuation case.
- Sentiment analysis depends on the words included in the dictionaries.
- The application is designed primarily for English text.

## 11. Author

**Project:** Text Analyzer  
**Language:** Java
