import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class bai3 {

    public static void main(String[] args) {
        String csvFile = "hotel-review.csv";
        analyzeAspectSentiment(csvFile);
    }

    private static void analyzeAspectSentiment(String filePath) {
        Map<String, Map<String, Integer>> aspectSentimentMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            
            String line;
            while ((line = br.readLine()) != null) {
                String[] columns = line.split(";");
                if (columns.length < 5) continue;

                String aspect = columns[3].trim();    // Cột Aspect
                String sentiment = columns[4].trim().toLowerCase(); // Cột Sentiment (positive/negative)

                aspectSentimentMap.putIfAbsent(aspect, new HashMap<>());
                Map<String, Integer> sentimentCounts = aspectSentimentMap.get(aspect);
            
                sentimentCounts.put(sentiment, sentimentCounts.getOrDefault(sentiment, 0) + 1);
            }

            String maxPositiveAspect = "";
            int maxPositiveCount = -1;

            String maxNegativeAspect = "";
            int maxNegativeCount = -1;

            for (Map.Entry<String, Map<String, Integer>> entry : aspectSentimentMap.entrySet()) {
                String aspect = entry.getKey();
                Map<String, Integer> sentiments = entry.getValue();

                int positive = sentiments.getOrDefault("positive", 0);
                int negative = sentiments.getOrDefault("negative", 0);

                if (positive > maxPositiveCount) {
                    maxPositiveCount = positive;
                    maxPositiveAspect = aspect;
                }
                if (negative > maxNegativeCount) {
                    maxNegativeCount = negative;
                    maxNegativeAspect = aspect;
                }
            }

            // --- IN KẾT QUẢ ---
            System.out.println("=== KET QUA PHAN TICH THEO KHIA CANH ===");
            System.out.println("1. Khia canh nhan nhieu danh gia tich cuc nhat");
            System.out.println("   -> [" + maxPositiveAspect + "] voi " + maxPositiveCount + " luot.");
            
            System.out.println("\n2. Khia canh nhan nhieu danh gia tieu cuc nhat:");
            System.out.println("   -> [" + maxNegativeAspect + "] voi " + maxNegativeCount + " luot.");

        } catch (IOException e) {
            System.err.println("Lỗi: " + e.getMessage());
        }
    }
}
