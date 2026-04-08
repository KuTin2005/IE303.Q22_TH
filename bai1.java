import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class bai1 {

    public static void main(String[] args) {
        String stopwordFile = "stopwords.txt";
        String csvFile = "hotel-review.csv";
        Set<String> stopWords = loadStopWords(stopwordFile);

        processReviews(csvFile, stopWords);
    }

    private static Set<String> loadStopWords(String filePath) {
        Set<String> set = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Đưa về chữ thường và cắt khoảng trắng thừa
                set.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi đọc file stopword: " + e.getMessage());
        }
        return set;
    }

    private static void processReviews(String filePath, Set<String> stopWords) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            
            String line;
            System.out.println("--- KẾT QUẢ XỬ LÝ (Dòng mẫu) ---");
            
            while ((line = br.readLine()) != null) {
                String[] columns = line.split(";");
                if (columns.length < 2) continue;

                String id = columns[0];
                String originalContent = columns[1];
                String lowerContent = originalContent.toLowerCase();
                String[] words = lowerContent.split("\\s+");
                List<String> filteredWords = new ArrayList<>();
                for (String word : words) {
                    String cleanWord = word.replaceAll("[.,!?;:]", "");
                    
                    if (!cleanWord.isEmpty() && !stopWords.contains(cleanWord)) {
                        filteredWords.add(cleanWord);
                    }
                }

                // In kết quả demo
                System.out.println("ID: " + id);
                System.out.println("Ban dau: " + originalContent);
                System.out.println("Sau khi xu ly: " + filteredWords);
                System.out.println("--------------------------------");
            }
        } catch (IOException e) {
            System.err.println("Loi khi doc file: " + e.getMessage());
        }
    }
}
