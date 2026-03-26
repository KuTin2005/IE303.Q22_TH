import java.util.*;

class Point {
    int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }
}

public class ConvexHull {   
    public static long crossProduct(Point a, Point b, Point c) {
        return (long)(b.x - a.x) * (c.y - a.y) - (long)(b.y - a.y) * (c.x - a.x);
    }

    public static void findWarningStations(List<Point> points) {
        int n = points.size();
        if (n <= 2) return;

        // 1. Sắp xếp điểm theo x, rồi theo y
        points.sort((p1, p2) -> p1.x != p2.x ? p1.x - p2.x : p1.y - p2.y);

        List<Point> hull = new ArrayList<>();

        // 2. Xây dựng bao dưới
        for (Point p : points) {
            while (hull.size() >= 2 && crossProduct(hull.get(hull.size() - 2), hull.get(hull.size() - 1), p) <= 0) {
                hull.remove(hull.size() - 1);
            }
            hull.add(p);
        }

        // 3. Xây dựng bao trên
        int lowerSize = hull.size();
        for (int i = n - 2; i >= 0; i--) {
            Point p = points.get(i);
            while (hull.size() > lowerSize && crossProduct(hull.get(hull.size() - 2), hull.get(hull.size() - 1), p) <= 0) {
                hull.remove(hull.size() - 1);
            }
            hull.add(p);
        }
        hull.remove(hull.size() - 1); // Xóa điểm trùng

        // Output kết quả
        for (Point p : hull) {
            System.out.println(p.x + " " + p.y);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        List<Point> pts = new ArrayList<>();
        for (int i = 0; i < n; i++) pts.add(new Point(sc.nextInt(), sc.nextInt()));
        
        findWarningStations(pts);
    }
}