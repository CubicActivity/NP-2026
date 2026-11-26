/*
Implement a simple system for the FINKI Shop online store that reads products from standard input, stores them, and filters, sorts and prints statistics about them.

The store sells two kinds of products: physical products (PhysicalProduct), which are shipped, and digital products (DigitalProduct), which are downloaded. Both inherit from the abstract class Product.
1. Exceptions

    InvalidProductException – created with the constructor InvalidProductException(String line), with the message Invalid product: <line>.
    CategoryNotFoundException – created with the constructor CategoryNotFoundException(String category), with the message Category <category> not found.

Both are checked exceptions (they extend Exception).
2. Abstract class Product

The class implements the generic interface Comparable<Product> and stores int id, String name, String category and double basePrice. It must provide:

    the constructor Product(int id, String name, String category, double basePrice) and the methods getId(), getName(), getCategory(), getBasePrice();
    the abstract method double getFinalPrice() – the final price of the product (computed differently for each kind);
    the abstract method char getTypeCode() – 'P' for physical, 'D' for digital products;
    a compareTo method defining the natural order: by final price ascending, then by name ascending (lexicographic, case-sensitive), then by id ascending;
    a toString() method returning: String.format("%c %-5d %-15s %-12s %10.2f", typeCode, id, name, category, finalPrice);
    the static method static Product createProduct(String line) throws InvalidProductException (described below).

3. Class PhysicalProduct

Extends Product and additionally stores double weight (in kg). It has the constructor PhysicalProduct(int id, String name, String category, double basePrice, double weight) and the methods getWeight() and getShippingCost().

    The shipping cost is 60 if weight ≤ 1, otherwise 60 + 30 · (weight − 1).
    The final price is basePrice + shippingCost.
    toString() calls the parent's toString() and appends String.format(" | %.2f kg", weight).

4. Class DigitalProduct

Extends Product and additionally stores int sizeMb (in MB). It has the constructor DigitalProduct(int id, String name, String category, double basePrice, int sizeMb) and the method getSizeMb().

    There is no shipping cost, and digital products have a 10% discount: the final price is basePrice * 0.9.
    toString() calls the parent's toString() and appends String.format(" | %d MB", sizeMb).

5. Line format and createProduct

Each product is given on one line with exactly 6 fields separated by ;:

TYPE;id;name;category;basePrice;extra

where TYPE is P or D, and extra is the weight (for P) or the size in MB (for D). Trim every field before parsing. Example: P;101;Laptop;electronics;45000;2.5.

createProduct creates an object of the appropriate subclass. It throws InvalidProductException if:

    the number of fields is not exactly 6 (tip: use line.split(";", -1) so that trailing empty fields are kept);
    the type is not P or D;
    id, basePrice or extra cannot be parsed (int for id and sizeMb, double for the price and weight);
    basePrice < 0, or weight ≤ 0, or sizeMb ≤ 0.

6. Class Store

Stores all products in a list. Implement:

    int readProducts(InputStream is) throws IOException – reads all lines using a BufferedReader. Blank lines (empty or whitespace only) are ignored and not counted. Invalid lines are skipped and counted. Returns the number of successfully read products.
    int getInvalidLines() – returns how many invalid lines were skipped.
    void printSorted(OutputStream os) – using a PrintWriter, prints all products (one per line, using toString()) in natural order.
    void printByCategory(OutputStream os, String category) throws CategoryNotFoundException – prints only the products of the given category (exact, case-sensitive match), sorted with a Comparator: by name ascending, ignoring case (String.CASE_INSENSITIVE_ORDER), then by final price descending, then by id ascending. If there are no products in that category, throws CategoryNotFoundException.
    void printStatistics(OutputStream os) – prints:

Total: <n> (physical: <p>, digital: <d>)
Cheapest: <cheapest product>
Most expensive: <most expensive product>
Average price: <average final price, %.2f>

The cheapest and most expensive products are the minimum and maximum according to the natural order. If there are no products, print only No products.

Important: in the printing methods, call flush() on the PrintWriter at the end, but do not close() it – that would also close System.out.
7. Test class

The StoreTest class is given and must not be changed. The input consists of product lines, then a line COMMANDS, followed by commands: SORTED, CATEGORY <name> and STATS.

For example:
Input

P;201;Keyboard;electronics;1800;0.9
X;202;Mystery;other;100;1
P;203;Monitor;electronics;-5;4

D;204;Game;games;3000;0
D;205;Course;education;4000;abc
P;206;Tablet;electronics;12000
P;207;Cable;electronics;150;0.1;5
P;abc;Broken;electronics;100;1
D;208;Course;education;4000;700

P;209;Printer;office;7000;6.5
COMMANDS
SORTED
STATS
CATEGORY education
CATEGORY games

Result

Read products: 3
Invalid lines: 7
=== SORTED ===
P 201   Keyboard        electronics     1860.00 | 0.90 kg
D 208   Course          education       3600.00 | 700 MB
P 209   Printer         office          7225.00 | 6.50 kg
=== STATS ===
Total: 3 (physical: 2, digital: 1)
Cheapest: P 201   Keyboard        electronics     1860.00 | 0.90 kg
Most expensive: P 209   Printer         office          7225.00 | 6.50 kg
Average price: 4228.33
=== CATEGORY education ===
D 208   Course          education       3600.00 | 700 MB
=== CATEGORY games ===
Category games not found
*/
package Lab_exercises.Lab3A;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

class InvalidProductException extends Exception {
    public InvalidProductException(String line) {
        // TODO
        super("Invalid product: " + line);
    }
}

class CategoryNotFoundException extends Exception {
    public CategoryNotFoundException(String category) {
        // TODO
        super("Category " + category + " not found");
    }
}

abstract class Product implements Comparable<Product> {
    // TODO: id, name, category, basePrice
    int id;
    String name;
    String category;
    double basePrice;

    public Product(int id, String name, String category, double basePrice) {
        // TODO
        this.id = id;
        this.name = name;
        this.category = category;
        this.basePrice = basePrice;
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

    public abstract char getTypeCode();

    public static Product createProduct(String line) throws InvalidProductException {
        // TODO
        String [] parts = line.split(";", -1);

        if(parts.length != 6) throw new InvalidProductException(line);

        for(int i=0; i< parts.length; i++){
            parts[i] = parts[i].trim();
        }

        char type = parts[0].charAt(0);
        if (type != 'P' && type != 'D') throw new InvalidProductException(line);

        try {
            int id = Integer.parseInt(parts[1]);
            String name = parts[2];
            String category = parts[3];
            double basePrice = Double.parseDouble(parts[4]);


            if (basePrice < 0) throw new InvalidProductException(line);

            if (type == 'P') {
                double weight = Double.parseDouble(parts[5]);
                if (weight <= 0) throw new InvalidProductException(line);

                return new PhysicalProduct(id, name, category, basePrice, weight);
            } else {
                int sizeMb = Integer.parseInt(parts[5]);
                if (sizeMb <= 0) throw new InvalidProductException(line);

                return new DigitalProduct(id, name, category, basePrice, sizeMb);
            }

        }catch (NumberFormatException e){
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
        return String.format("%c %-5d %-15s %-12s %10.2f", this.getTypeCode(), id, name, category, this.getFinalPrice());
    }




}

class PhysicalProduct extends Product {
    // TODO
    double weight;

    public PhysicalProduct(int id, String name, String category, double basePrice, double weight) {
        super(id, name, category, basePrice);
        // TODO
        this.weight = weight;
    }

    public double getWeight() {
        // TODO
        return weight;
    }

    public double getShippingCost() {
        // TODO
        return weight <= 1 ? 60 : 60 + 30 * (weight-1);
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
        // TODO
        return super.toString() + String.format(" | %.2f kg", weight);
    }
}

class DigitalProduct extends Product {
    // TODO
    int sizeMb;

    public DigitalProduct(int id, String name, String category, double basePrice, int sizeMb) {
        super(id, name, category, basePrice);
        // TODO
        this.sizeMb = sizeMb;
    }

    public int getSizeMb() {
        // TODO
        return sizeMb;
    }

    @Override
    public double getFinalPrice() {
        // TODO
        return basePrice * 0.9;
    }

    @Override
    public char getTypeCode() {
        return 'D';
    }

    // TODO: toString()

    @Override
    public String toString() {
        return super.toString() + String.format(" | %d MB", sizeMb);
    }
}

class Store {
    // TODO
    List<Product> products;
    int invalidLines;

    public Store() {
        this.products = new ArrayList<>();
    }

    public int readProducts(InputStream is) throws IOException {
        // TODO
        int count = 0;
        int invalid = 0;

        BufferedReader r = new BufferedReader(new InputStreamReader(is));
        String line;


        while( (line = r.readLine()) != null){
            // Blank lines are ignored and aren't counted
            if (line.trim().isEmpty()) {
                continue;
            }

            try{
                Product product = Product.createProduct(line);
                products.add(product);
                count++;
            }catch (InvalidProductException e){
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
        List<Product> matchingCategory = products.stream().filter(p -> p.getCategory().equals(category)).collect(Collectors.toList());

        if(matchingCategory.isEmpty()) throw new CategoryNotFoundException(category);

        PrintWriter r = new PrintWriter(os);
        matchingCategory.stream().sorted(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Comparator.comparingDouble(Product::getFinalPrice).reversed())
                .thenComparingInt(Product::getId))
                .forEach(r::println);

        r.flush();
    }

    public void printStatistics(OutputStream os) {
        // TODO
        PrintWriter r = new PrintWriter(os);
        if (!products.isEmpty()){
            long pCount = products.stream().filter(p -> p.getTypeCode() == 'P').count();
            long dCount = products.stream().filter(d -> d.getTypeCode() == 'D').count();
            r.println("Total: " + products.size() + " (physical: " + pCount + ", digital: " + dCount + ")");

            Product cheapest = products.stream().min(Comparator.comparingDouble(Product::getFinalPrice)).orElse(null);
            Product mostExpensive = products.stream().max(Comparator.comparingDouble(Product::getFinalPrice)).orElse(null);

            double averagePrice = products.stream().mapToDouble(Product::getFinalPrice).average().orElse(0.0);

            r.println("Cheapest: " + cheapest);
            r.println("Most expensive: " + mostExpensive);
            r.printf("Average price: %.2f\n", averagePrice);

        }else r.println("No products");


        r.flush();
    }
}

public class StoreTest {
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
                default:
                    System.out.println("Unknown command");
            }
        }
    }
}
