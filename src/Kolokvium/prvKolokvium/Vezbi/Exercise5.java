//import java.util.Scanner;
//
//class MinMax<T extends Comparable<T>> {
//    private T minimum;
//    private T maximum;
//    private int totalCount;
//    private int minCount;
//    private int maxCount;
//
//    public MinMax() {
//        this.totalCount = 0;
//        this.minimum = null;
//        this.maximum = null;
//        this.minCount = 0;
//        this.maxCount = 0;
//    }
//
//    public void update(T s) {
//        if (totalCount == 0) {
//            minimum = s;
//            maximum = s;
//            minCount = 1;
//            maxCount = 1;
//        } else {
//            // Проверка за минимум
//            int cmpMin = s.compareTo(minimum);
//            if (cmpMin < 0) {
//                minimum = s;
//                minCount = 1;
//            } else if (cmpMin == 0) {
//                minCount++;
//            }
//
//            // Проверка за максимум
//            int cmpMax = s.compareTo(maximum);
//            if (cmpMax > 0) {
//                maximum = s;
//                maxCount = 1;
//            } else if (cmpMax == 0) {
//                maxCount++;
//            }
//        }
//        totalCount++;
//    }
//
//    public T max() {
//        return maximum;
//    }
//
//    public T min() {
//        return minimum;
//    }
//
//    @Override
//    public String toString() {
//        int differentCount;
//        if (minimum.compareTo(maximum) == 0) {
//            differentCount = 0;
//        } else {
//            differentCount = totalCount - (minCount + maxCount);
//        }
//        return minimum + " " + maximum + " " + differentCount +"\n";
//    }
//}
//
//public class MinAndMax {
//    public static void main(String[] args) throws ClassNotFoundException {
//        Scanner scanner = new Scanner(System.in);
//        int n = scanner.nextInt();
//        MinMax<String> strings = new MinMax<String>();
//        for(int i = 0; i < n; ++i) {
//            String s = scanner.next();
//            strings.update(s);
//        }
//        System.out.println(strings);
//        MinMax<Integer> ints = new MinMax<Integer>();
//        for(int i = 0; i < n; ++i) {
//            int x = scanner.nextInt();
//            ints.update(x);
//        }
//        System.out.println(ints);
//    }
//}