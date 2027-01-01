package Ispitni.vtorKolokvium.Vezbi.Exercise18;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

interface Clusterable<T> {
    long getId();

    double distanceTo(T other);
}

class Cluster<T extends Clusterable<T>> {
    private final Map<Long, T> elements = new HashMap<>();

    public void addItem(T element) {
        elements.put(element.getId(), element);
    }

    public void near(long id, int top) {
        T target = elements.get(id);
        List<T> nearest = elements.values().stream()
                .filter(element -> element.getId() != id)
                .sorted(Comparator.comparingDouble(target::distanceTo))
                .limit(top)
                .collect(Collectors.toList());
        IntStream.range(0, nearest.size())
                .mapToObj(i -> String.format("%d. %d -> %.3f",
                        i + 1, nearest.get(i).getId(), target.distanceTo(nearest.get(i))))
                .forEach(System.out::println);
    }
}

class Point2D implements Clusterable<Point2D> {
    private final long id;
    private final float x;
    private final float y;

    public Point2D(long id, float x, float y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public double distanceTo(Point2D other) {
        return Math.sqrt(Math.pow(x - other.x, 2) + Math.pow(y - other.y, 2));
    }
}

/**
 * January 2016 Exam problem 2
 */
public class ClusterTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Cluster<Point2D> cluster = new Cluster<>();
        int n = scanner.nextInt();
        scanner.nextLine();
        for (int i = 0; i < n; ++i) {
            String line = scanner.nextLine();
            String[] parts = line.split(" ");
            long id = Long.parseLong(parts[0]);
            float x = Float.parseFloat(parts[1]);
            float y = Float.parseFloat(parts[2]);
            cluster.addItem(new Point2D(id, x, y));
        }
        int id = scanner.nextInt();
        int top = scanner.nextInt();
        cluster.near(id, top);
        scanner.close();
    }
}