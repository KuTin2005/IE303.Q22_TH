public class bai3 {
    public static void main(String[] args) {
        double r = 1.0; // Bán kính
        double area = approximateArea(r);
        
        System.out.println("Dien tich xap xi voi r= " + r + " la: " + area);
        System.out.println("Gia tri xap xi ccua PI la: " + area); 
    }

    public static double approximateArea(double r) {
        int count = 0;
        double step = 0.001;
        for (double x = -r; x <= r; x += step) {
            for (double y = -r; y <= r; y += step) {
                if (x * x + y * y <= r * r) {
                    count++;
                }
            }
        }
        return count * (step * step);
    }
}