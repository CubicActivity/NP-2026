package Lab_exercises.Lab3B;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

class InvalidProductException extends Exception {
    public InvalidProductException(String line) {
        // TODO: порака / message: "Invalid product: <line>"
        super("Invalid product: " + line);
    }
}

class CategoryNotFoundException extends Exception {
    public CategoryNotFoundException(String category) {
        // TODO: порака / message: "Category <category> not found"
        super("Category " + category + " not found");
    }
}

// Продолжете од решението на Дел А / Continue from your Part A solution

abstract class Product implements Comparable<Product> {
    // TODO: id, name, category, basePrice
    int id;
    String name;
    String category;
    double basePrice;

    ArrayList<Integer> ratings;


    public Product(int id, String name, String category, double basePrice) {
        // TODO
        this.id = id;
        this.name = name;
        this.category = category;
        this.basePrice = basePrice;
        this.ratings = new ArrayList<>();
    }

    public Product(int id, String name, String category, double basePrice, String[] ratings) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.basePrice = basePrice;
        this.ratings = new ArrayList<>();
        for (String rating : ratings) {
            this.ratings.add(Integer.parseInt(rating));
        }
    }

    // TODO: getId(), getName(), getCategory(), getBasePrice()
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public abstract double getFinalPrice();

    // NEW (Дел Б / Part B)
    public void addRating(int rating) {
        // TODO
        ratings.add(rating);

    }

    // NEW
    public int getRatingCount() {
        // TODO
        return ratings.size();

    }

    // NEW
    public double getAverageRating() {
        // TODO
        return ratings.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }

    public abstract char getTypeCode();

    public static Product createProduct(String line) throws InvalidProductException {
        // TODO
        String[] parts = line.split(";", -1);

        if (parts.length != 6 && parts.length != 7) {
            throw new InvalidProductException(line);
        }

        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }

        char type = parts[0].charAt(0);
        if (type != 'P' && type != 'D') {
            throw new InvalidProductException(line);
        }

        try {
            int id = Integer.parseInt(parts[1]);
            String name = parts[2];
            String category = parts[3];
            double basePrice = Double.parseDouble(parts[4]);

            if (basePrice < 0) {
                throw new InvalidProductException(line);
            }

            if (parts.length == 6) {
                if (type == 'P') {
                    double weight = Double.parseDouble(parts[5]);
                    if (weight <= 0) throw new InvalidProductException(line);
                    return new PhysicalProduct(id, name, category, basePrice, weight);
                } else {
                    int sizeMb = Integer.parseInt(parts[5]);
                    if (sizeMb <= 0) throw new InvalidProductException(line);
                    return new DigitalProduct(id, name, category, basePrice, sizeMb);
                }
            }
            else {
                if (parts[6].isEmpty()) {
                    throw new InvalidProductException(line);
                }

                String[] ratingParts = parts[6].split(",");
                ArrayList<Integer> parsedRatings = new ArrayList<>();

                for (String rStr : ratingParts) {
                    rStr = rStr.trim();
                    if (rStr.isEmpty()) {
                        throw new InvalidProductException(line);
                    }
                    int rating = Integer.parseInt(rStr);
                    if (rating < 1 || rating > 5) {
                        throw new InvalidProductException(line);
                    }
                    parsedRatings.add(rating);
                }

                if (type == 'P') {
                    double weight = Double.parseDouble(parts[5]);
                    if (weight <= 0) throw new InvalidProductException(line);
                    PhysicalProduct p = new PhysicalProduct(id, name, category, basePrice, weight);
                    p.ratings.addAll(parsedRatings);
                    return p;
                } else {
                    int sizeMb = Integer.parseInt(parts[5]);
                    if (sizeMb <= 0) throw new InvalidProductException(line);
                    DigitalProduct d = new DigitalProduct(id, name, category, basePrice, sizeMb);
                    d.ratings.addAll(parsedRatings);
                    return d;
                }
            }

        } catch (NumberFormatException e) {
            throw new InvalidProductException(line);
        }
    }

    @Override
    public int compareTo(Product other) {
        // TODO
        return Comparator.comparingDouble(Product::getFinalPrice)
                .thenComparing(Product::getName)
                .thenComparingInt(Product::getId)
                .compare(this, other);
    }

    @Override
    public String toString() {
        // TODO
        return String.format(Locale.US, "%c %-5d %-15s %-12s %10.2f", this.getTypeCode(), id, name, category, this.getFinalPrice());
    }
}

class PhysicalProduct extends Product {
    // TODO: weight
    double weight;

    public PhysicalProduct(int id, String name, String category, double basePrice, double weight) {
        super(id, name, category, basePrice);
        // TODO
        this.weight = weight;
    }

    public PhysicalProduct(int id, String name, String category, double basePrice, double weight, String[] ratings) {
        super(id, name, category, basePrice, ratings);
        this.weight = weight;
    }


    public double getWeight() {
        // TODO
        return weight;
    }

    public double getShippingCost() {
        // TODO
        return weight <= 1 ? 60 : 60 + 30 * (weight - 1);
    }

    @Override
    public double getFinalPrice() {
        // TODO
        return getBasePrice() + getShippingCost();
    }

    @Override
    public char getTypeCode() {
        return 'P';
    }

    // TODO: toString()
    @Override
    public String toString() {
        return super.toString() + String.format(Locale.US, " | %.2f kg", weight);
    }
}

class DigitalProduct extends Product {
    // TODO: sizeMb
    int sizeMb;

    public DigitalProduct(int id, String name, String category, double basePrice, int sizeMb) {
        super(id, name, category, basePrice);
        // TODO
        this.sizeMb = sizeMb;
    }

    public DigitalProduct(int id, String name, String category, double basePrice, int sizeMb, String[] ratings) {
        super(id, name, category, basePrice, ratings);
        this.sizeMb = sizeMb;
    }

    public int getSizeMb() {
        // TODO
        return sizeMb;
    }

    @Override
    public double getFinalPrice() {
        // TODO
        return getBasePrice() * 0.9;
    }

    @Override
    public char getTypeCode() {
        return 'D';
    }

    // TODO: toString()
    @Override
    public String toString() {
        return super.toString() + String.format(Locale.US, " | %d MB", sizeMb);
    }
}

class Store {
    // TODO: листа од производи, бројач на невалидни линии / list of products, invalid-line counter
    List<Product> products;
    int invalidLines;

    public Store() {
        this.products = new ArrayList<>();
        this.invalidLines = 0;
    }

    public int readProducts(InputStream is) throws IOException {
        // TODO
        int count = 0;
        int invalid = 0;

        BufferedReader r = new BufferedReader(new InputStreamReader(is));
        String line;

        while ((line = r.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }

            try {
                Product product = Product.createProduct(line);
                products.add(product);
                count++;
            } catch (InvalidProductException e) {
                invalid++;
            }
        }

        this.invalidLines = invalid;
        return count;
    }

    public int getInvalidLines() {
        // TODO
        return invalidLines;
    }

    public void printSorted(OutputStream os) {
        // TODO
        PrintWriter r = new PrintWriter(os);
        products.stream().sorted().forEach(r::println);
        r.flush();
    }

    public void printByCategory(OutputStream os, String category) throws CategoryNotFoundException {
        // TODO
        List<Product> matchingCategory = products.stream()
                .filter(p -> p.getCategory().equals(category))
                .collect(Collectors.toList());

        if (matchingCategory.isEmpty()) {
            throw new CategoryNotFoundException(category);
        }

        PrintWriter r = new PrintWriter(os);
        matchingCategory.stream()
                .sorted(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Comparator.comparingDouble(Product::getFinalPrice).reversed())
                        .thenComparingInt(Product::getId))
                .forEach(r::println);

        r.flush();
    }

    public void printStatistics(OutputStream os) {
        // TODO
        PrintWriter r = new PrintWriter(os);
        if (!products.isEmpty()) {
            long pCount = products.stream().filter(p -> p.getTypeCode() == 'P').count();
            long dCount = products.stream().filter(d -> d.getTypeCode() == 'D').count();
            r.println("Total: " + products.size() + " (physical: " + pCount + ", digital: " + dCount + ")");

            Product cheapest = products.stream().min(Comparator.comparingDouble(Product::getFinalPrice)).orElse(null);
            Product mostExpensive = products.stream().max(Comparator.comparingDouble(Product::getFinalPrice)).orElse(null);

            double averagePrice = products.stream().mapToDouble(Product::getFinalPrice).average().orElse(0.0);

            r.println("Cheapest: " + cheapest);
            r.println("Most expensive: " + mostExpensive);
            r.printf(Locale.US, "Average price: %.2f\n", averagePrice);
        } else {
            r.println("No products");
        }
        r.flush();
    }

    // NEW (Дел Б / Part B)
    public void printTopRated(OutputStream os, int n) {
        // TODO
        if (n < 1) throw new IllegalArgumentException();
        PrintWriter pw = new PrintWriter(os);

        List<Product> ratedProducts = products.stream()
                .filter(p -> p.getRatingCount() > 0)
                .sorted(
                        Comparator.comparingDouble(Product::getAverageRating).reversed()
                                .thenComparing(Comparator.comparingInt(Product::getRatingCount).reversed())
                                .thenComparingDouble(Product::getFinalPrice)
                                .thenComparingInt(Product::getId)
                )
                .limit(n)
                .collect(Collectors.toList());

        if (ratedProducts.isEmpty()) {
            pw.println("No rated products");
        } else {
            int rank = 1;
            for (Product p : ratedProducts) {
                pw.printf(Locale.US, "%d. %-15s %.2f (%d)%n", rank++, p.getName(), p.getAverageRating(), p.getRatingCount());
            }
        }
        pw.flush();
    }

    // NEW
    public void printCategoryReport(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        if (products.isEmpty()) {
            pw.println("No products");
            pw.flush();
            return;
        }

        // maps containing category as key, and statistics for said category in value
        Map<String, DoubleSummaryStatistics> res = products.stream().collect(Collectors.groupingBy(Product::getCategory, TreeMap::new, Collectors.summarizingDouble(Product::getFinalPrice)));

        Map<String, DoubleSummaryStatistics> map = products.stream().collect(
                Collectors.groupingBy(Product::getCategory, TreeMap::new, Collectors.summarizingDouble(Product::getFinalPrice)));

        // for each category with a statistics object
        res.forEach( (category, statistics) -> {
            pw.printf("%-12s count: %d, min: %.2f, max: %.2f, avg: %.2f%n",category, statistics.getCount(), statistics.getMin(), statistics.getMax(), statistics.getAverage());
        });

        pw.flush();
    }

    // NEW
    public List<Product> filter(Predicate<? super Product> condition) {
        // TODO
        if (condition == null) {
            throw new IllegalArgumentException();
        }
        return products.stream()
                .filter(condition)
                .sorted()
                .collect(Collectors.toList());

    }
}

public class StoreTest {
    private static void printList(List<Product> list) {
        if (list.isEmpty()) {
            System.out.println("No products");
        }
        list.forEach(System.out::println);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder productLines = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null && !line.trim().equals("COMMANDS")) {
            productLines.append(line).append("\n");
        }

        Store store = new Store();
        int read = store.readProducts(
                new ByteArrayInputStream(productLines.toString().getBytes(StandardCharsets.UTF_8)));
        System.out.println("Read products: " + read);
        System.out.println("Invalid lines: " + store.getInvalidLines());

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+");
            System.out.println("=== " + line + " ===");
            switch (parts[0]) {
                case "SORTED":
                    store.printSorted(System.out);
                    break;
                case "CATEGORY":
                    try {
                        store.printByCategory(System.out, parts[1]);
                    } catch (CategoryNotFoundException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "STATS":
                    store.printStatistics(System.out);
                    break;
                case "TOP":
                    try {
                        store.printTopRated(System.out, Integer.parseInt(parts[1]));
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                    }
                    break;
                case "REPORT":
                    store.printCategoryReport(System.out);
                    break;
                case "FILTER_PRICE": {
                    double from = Double.parseDouble(parts[1]);
                    double to = Double.parseDouble(parts[2]);
                    printList(store.filter(p -> p.getFinalPrice() >= from && p.getFinalPrice() <= to));
                    break;
                }
                case "FILTER_RATING": {
                    double minRating = Double.parseDouble(parts[1]);
                    printList(store.filter(p -> p.getRatingCount() > 0 && p.getAverageRating() >= minRating));
                    break;
                }
                case "FILTER_HEAVY": {
                    double minWeight = Double.parseDouble(parts[1]);
                    Predicate<Product> heavy = p -> p instanceof PhysicalProduct
                            && ((PhysicalProduct) p).getWeight() > minWeight;
                    printList(store.filter(heavy));
                    break;
                }
                case "FILTER_NULL":
                    try {
                        store.filter(null);
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                    }
                    break;
                default:
                    System.out.println("Unknown command");
            }
        }
    }
}