import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class bai4 {

    public static void main(String[] args) {
        String stopwordFile = "stopwords.txt";
        String csvFile = "hotel-review.csv";

        Set<String> stopWords = loadStopWords(stopwordFile);
        analyzeSentimentWords(csvFile, stopWords);
    }

    private static Set<String> loadStopWords(String filePath) {
        Set<String> set = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                set.add(line.trim().toLowerCase());
            }
        } catch (Exception e) { }
        return set;
    }

    private static void analyzeSentimentWords(String filePath, Set<String> stopWords) {
        Map<String, Integer> positiveWords = new HashMap<>();
        Map<String, Integer> negativeWords = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            
            String line;
            while ((line = br.readLine()) != null) {
                String[] columns = line.split(";");
                if (columns.length < 5) continue;

                String content = columns[1].toLowerCase();
                String sentiment = columns[4].trim().toLowerCase();

                String[] words = content.split("\\s+");
                for (String w : words) {
                    String cleanWord = w.replaceAll("[.,!?;:]", "");
                    if (!cleanWord.isEmpty() && !stopWords.contains(cleanWord)) {
                        if (sentiment.equals("positive")) {
                            positiveWords.put(cleanWord, positiveWords.getOrDefault(cleanWord, 0) + 1);
                        } else if (sentiment.equals("negative")) {
                            negativeWords.put(cleanWord, negativeWords.getOrDefault(cleanWord, 0) + 1);
                        }
                    }
                }
            }

            System.out.println("=== 5 tu mang y nghia tich cuc ===");
            printTopWords(positiveWords, 5);

            // In kết quả Top 5 từ Tiêu cực
            System.out.println("\n=== 5 tu mang y nghia tieu cuc ===");
            printTopWords(negativeWords, 5);

        } catch (IOException e) {
            System.err.println("Loi: " + e.getMessage());
        }
    }

    private static void printTopWords(Map<String, Integer> wordMap, int limit) {
        wordMap.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(limit)
            .forEach(entry -> System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " lần)"));
    }
}