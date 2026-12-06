
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class FileHandler {

    public static String readFile(String filePath) throws IOException {
        return Files.readString(
                Path.of(filePath),
                StandardCharsets.UTF_8
        );
    }

    public static Set<String> loadWordList(String filePath)
            throws IOException {

        Set<String> words = new HashSet<>();

        List<String> lines = Files.readAllLines(
                Path.of(filePath),
                StandardCharsets.UTF_8
        );

        for (String line : lines) {
            String word = line.trim().toLowerCase();

            if (!word.isEmpty() && !word.startsWith("#")) {
                words.add(word);
            }
        }

        return words;
    }

    public static void writeFile(String filePath, String content)
            throws IOException {

        Files.writeString(
                Path.of(filePath),
                content,
                StandardCharsets.UTF_8
        );
    }
}
