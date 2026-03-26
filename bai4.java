import java.util.*;

public class bai4 {
    public static void main(String[] args) {
        int[] A = {1, 2, 7, 4, 3, 3, 10};
        int k = 8;
        
        // dp[i] lưu độ dài lớn nhất của dãy con có tổng bằng i
        int[] dp = new int[k + 1];
        Arrays.fill(dp, -1);
        dp[0] = 0;
        
        // parent[i][j] dùng để truy vết phần tử đã chọn
        int[][] parent = new int[A.length + 1][k + 1];

        for (int i = 0; i < A.length; i++) {
            for (int j = k; j >= A[i]; j--) {
                if (dp[j - A[i]] != -1) {
                    if (dp[j - A[i]] + 1 > dp[j]) {
                        dp[j] = dp[j - A[i]] + 1;
                        parent[i + 1][j] = A[i]; // Đánh dấu phần tử A[i] được chọn cho tổng j
                    }
                }
            }
        }

        // Truy vết kết quả
        if (dp[k] != -1) {
            List<Integer> result = new ArrayList<>();
            int tempK = k;
            for (int i = A.length; i > 0; i--) {
                if (parent[i][tempK] != 0) {
                    result.add(parent[i][tempK]);
                    tempK -= parent[i][tempK];
                }
            }
            Collections.reverse(result);
            System.out.println("day con dai nhat: " + result);
        } else {
            System.out.println("khong co day con nao thoa man");
        }
    }
}