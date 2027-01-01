package Ispitni.vtorKolokvium.Vezbi.Exercise8;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class InvalidIDException extends Exception {
    public InvalidIDException(String id) {
        super(String.format("ID %s is not valid", id));
    }
}

class InvalidDimensionException extends Exception {
    public InvalidDimensionException() {
        super("Dimension 0 is not allowed!");
    }
}

abstract class Shape {
    private static int counter = 0;

    private final String userId;
    private final int number; // реден број на креирање, за форми со иста плоштина/периметар

    public Shape(String userId) {
        this.userId = userId;
        this.number = counter++;
    }

    public abstract double getArea();

    public abstract double getPerimeter();

    public abstract void scale(double coef);

    public String getUserId() {
        return userId;
    }

    public int getNumber() {
        return number;
    }

    @Override
    public String toString() {
        return String.format("Area: %.2f Perimeter: %.2f", getArea(), getPerimeter());
    }
}

class Circle extends Shape {
    private double radius;

    public Circle(String userId, double radius) {
        super(userId);
        this.radius = radius;
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public double getPerimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public void scale(double coef) {
        radius *= coef;
    }

    @Override
    public String toString() {
        return String.format("Circle -> Radius: %.2f %s", radius, super.toString());
    }
}

class Square extends Shape {
    private double side;

    public Square(String userId, double side) {
        super(userId);
        this.side = side;
    }

    @Override
    public double getArea() {
        return side * side;
    }

    @Override
    public double getPerimeter() {
        return 4 * side;
    }

    @Override
    public void scale(double coef) {
        side *= coef;
    }

    @Override
    public String toString() {
        return String.format("Square: -> Side: %.2f %s", side, super.toString());
    }
}

class Rectangle extends Shape {
    private double length;
    private double height;

    public Rectangle(String userId, double length, double height) {
        super(userId);
        this.length = length;
        this.height = height;
    }

    @Override
    public double getArea() {
        return length * height;
    }

    @Override
    public double getPerimeter() {
        return 2 * (length + height);
    }

    @Override
    public void scale(double coef) {
        length *= coef;
        height *= coef;
    }

    @Override
    public String toString() {
        return String.format("Rectangle: -> Sides: %.2f, %.2f %s", length, height, super.toString());
    }
}

class ShapeFactory {
    public static Shape create(String line) throws InvalidIDException, InvalidDimensionException {
        String[] parts = line.trim().split("\\s+");
        int type = Integer.parseInt(parts[0]);
        String userId = parts[1];

        if (!userId.matches("[a-zA-Z0-9]{6}")) {
            throw new InvalidIDException(userId);
        }

        double first = readDimension(parts[2]);
        switch (type) {
            case 1:
                return new Circle(userId, first);
            case 2:
                return new Square(userId, first);
            case 3:
                return new Rectangle(userId, first, readDimension(parts[3]));
            default:
                throw new IllegalArgumentException("Unknown shape type: " + type);
        }
    }

    private static double readDimension(String text) throws InvalidDimensionException {
        double dimension = Double.parseDouble(text);
        if (dimension == 0) {
            throw new InvalidDimensionException();
        }
        return dimension;
    }
}

class Canvas {
    private static final Comparator<Shape> BY_AREA =
            Comparator.comparingDouble(Shape::getArea).thenComparingInt(Shape::getNumber);
    private static final Comparator<Shape> BY_PERIMETER =
            Comparator.comparingDouble(Shape::getPerimeter).thenComparingInt(Shape::getNumber);

    private final Set<Shape> shapes;

    public Canvas() {
        shapes = new TreeSet<>(BY_AREA);
    }

    public void readShapes(InputStream is) {
        Scanner scanner = new Scanner(is);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank()) {
                continue;
            }
            try {
                shapes.add(ShapeFactory.create(line));
            } catch (InvalidIDException e) {
                System.out.println(e.getMessage()); // продолжуваме со следната форма
            } catch (InvalidDimensionException e) {
                System.out.println(e.getMessage());
                break; // го прекинуваме читањето
            }
        }
    }

    public void scaleShapes(String userID, double coef) {
        shapes.stream()
                .filter(shape -> shape.getUserId().equals(userID))
                .forEach(shape -> shape.scale(coef));
    }

    public void printAllShapes(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        shapes.forEach(pw::println);
        pw.flush();
    }

    public void printByUserId(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);

        Map<String, Set<Shape>> byUser = shapes.stream()
                .collect(Collectors.groupingBy(
                        Shape::getUserId,
                        Collectors.toCollection(() -> new TreeSet<>(BY_PERIMETER))));

        Comparator<Map.Entry<String, Set<Shape>>> byCountDescending =
                Comparator.comparingInt(entry -> -entry.getValue().size());

        byUser.entrySet().stream()
                .sorted(byCountDescending.thenComparingDouble(entry -> sumOfAreas(entry.getValue())))
                .forEach(entry -> {
                    pw.println("Shapes of user: " + entry.getKey());
                    entry.getValue().forEach(pw::println);
                });
        pw.flush();
    }

    private static double sumOfAreas(Collection<Shape> shapes) {
        return shapes.stream().mapToDouble(Shape::getArea).sum();
    }

    public void statistics(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        DoubleSummaryStatistics stats = shapes.stream()
                .mapToDouble(Shape::getArea)
                .summaryStatistics();
        pw.println(String.format("count: %d\nsum: %.2f\nmin: %.2f\naverage: %.2f\nmax: %.2f",
                stats.getCount(), stats.getSum(), stats.getMin(), stats.getAverage(), stats.getMax()));
        pw.flush();
    }
}

public class CanvasTest {

    public static void main(String[] args) {
        Canvas canvas = new Canvas();

        System.out.println("READ SHAPES AND EXCEPTIONS TESTING");
        canvas.readShapes(System.in);

        System.out.println("BEFORE SCALING");
        canvas.printAllShapes(System.out);
        canvas.scaleShapes("123456", 1.5);
        System.out.println("AFTER SCALING");
        canvas.printAllShapes(System.out);

        System.out.println("PRINT BY USER ID TESTING");
        canvas.printByUserId(System.out);

        System.out.println("PRINT STATISTICS");
        canvas.statistics(System.out);
    }
}