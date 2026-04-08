import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class bai2 { 

    public static void main(String[] args) {
        String stopwordFile = "stopwords.txt";
        String csvFile = "hotel-review.csv";

        Set<String> stopWords = loadStopWords(stopwordFile);
        processStatistics(csvFile, stopWords);
    }

    private static Set<String> loadStopWords(String filePath) {
        Set<String> set = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                set.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc file stopword: " + e.getMessage());
        }
        return set;
    }

    private static void processStatistics(String filePath, Set<String> stopWords) {
        Map<String, Integer> wordCounts = new HashMap<>();
        Map<String, Integer> categoryCounts = new HashMap<>(); // Cột Sắc thái (Sentiment)
        Map<String, Integer> aspectCounts = new HashMap<>();   // Cột Đối tượng (Object/Aspect)

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            
            String line;
            while ((line = br.readLine()) != null) {
                // Tách cột theo dấu ;
                String[] columns = line.split(";");
                if (columns.length < 5) continue;

                String content = columns[1].toLowerCase();
                String aspect = columns[3].trim();    // Cột Aspect (ví dụ: ROOMS, SERVICE)
                String category = columns[4].trim();  // Cột Sentiment (ví dụ: positive)
                categoryCounts.put(category, categoryCounts.getOrDefault(category, 0) + 1);
                aspectCounts.put(aspect, aspectCounts.getOrDefault(aspect, 0) + 1);
                String[] words = content.split("\\s+");
                for (String w : words) {
                    String cleanWord = w.replaceAll("[.,!?;:]", "");
                    if (!cleanWord.isEmpty() && !stopWords.contains(cleanWord)) {
                        wordCounts.put(cleanWord, wordCounts.getOrDefault(cleanWord, 0) + 1);
                    }
                }
            }

            // --- IN KẾT QUẢ ---

            // A. Top 5 từ xuất hiện nhiều nhất
            System.out.println("=== TOP 5 TU XUAT HIEN NHIEU NHAT ===");
            wordCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .forEach(entry -> System.out.println(entry.getKey() + ": " + entry.getValue() + " lan"));

            // B. Thống kê theo phân loại
            System.out.println("\n=== THONG KE THEO YEU CAU PHAN LOAI ===");
            categoryCounts.forEach((k, v) -> System.out.println(k + ": " + v + " binh luan"));

            // C. Thống kê theo khía cạnh 
            System.out.println("\n=== THONG KE THEO KHIA CANH ===");
            aspectCounts.forEach((k, v) -> System.out.println(k + ": " + v + " binh luan"));

        } catch (IOException e) {
            System.err.println("Lỗi đọc file dữ liệu: " + e.getMessage());
        }
    }
}
