import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class bai5 {

    public static void main(String[] args) {
        String stopwordFile = "stopwords.txt";
        String csvFile = "hotel-review.csv";

        Set<String> stopWords = loadStopWords(stopwordFile);
        analyzeRelatedWords(csvFile, stopWords);
    }

    private static Set<String> loadStopWords(String filePath) {
        Set<String> set = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                set.add(line.trim().toLowerCase());
            }
        } catch (Exception e) {}
        return set;
    }

    private static void analyzeRelatedWords(String filePath, Set<String> stopWords) {
        Map<String, Integer> posCounts = new HashMap<>();
        Map<String, Integer> negCounts = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            
            String line;
            while ((line = br.readLine()) != null) {
                String[] cols = line.split(";");
                if (cols.length < 5) continue;

                String content = cols[1].toLowerCase();
                String sentiment = cols[4].trim().toLowerCase();
                
                String[] words = content.split("\\s+");
                for (String w : words) {
                    String clean = w.replaceAll("[.,!?;:]", "");
                    if (clean.length() > 1 && !stopWords.contains(clean)) {
                        if (sentiment.equals("positive")) {
                            posCounts.put(clean, posCounts.getOrDefault(clean, 0) + 1);
                        } else if (sentiment.equals("negative")) {
                            negCounts.put(clean, negCounts.getOrDefault(clean, 0) + 1);
                        }
                    }
                }
            }
            System.out.println("=== 5 tu lien quan nhat den tich cuc ===");
            printTopRelated(posCounts, negCounts, 5);

            System.out.println("\n=== 5tu lien quan nhat den tieu cuc ===");
            printTopRelated(negCounts, posCounts, 5);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void printTopRelated(Map<String, Integer> targetMap, Map<String, Integer> otherMap, int limit) {
        targetMap.entrySet().stream()
            .sorted((e1, e2) -> {
                int score2 = e2.getValue() - otherMap.getOrDefault(e2.getKey(), 0);
                int score1 = e1.getValue() - otherMap.getOrDefault(e1.getKey(), 0);
                return Integer.compare(score2, score1);
            })
            .limit(limit)
            .forEach(e -> System.out.println("- " + e.getKey() + " (Do lien quan: " + (e.getValue() - otherMap.getOrDefault(e.getKey(), 0)) + ")"));
    }
}