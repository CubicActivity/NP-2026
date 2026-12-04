/*
Main T1
Completion requirements

public class Lab5Task1 {
    private static final Inventory inventory = new Inventory();

    private static void run(String[] p) {
        switch (p[0]) {
            case "ADD":
                System.out.println("Added: " + inventory.addProduct(
                        new Product(p[1], p[2], p[3], Integer.parseInt(p[4]), Integer.parseInt(p[5]))));
                break;
            case "FIND": {
                Product product = inventory.findById(p[1]);
                System.out.println(product == null ? "Not found" : product.toString());
                break;
            }
            case "SIZE":
                System.out.println("Size: " + inventory.size());
                break;
            case "STOCK_ADD":
                System.out.println("Stock added: " + inventory.addStock(p[1], Integer.parseInt(p[2])));
                break;
            case "STOCK_REMOVE":
                System.out.println("Stock removed: " + inventory.removeStock(p[1], Integer.parseInt(p[2])));
                break;
            case "CATEGORIES":
                System.out.println("Categories: " + inventory.getCategories());
                break;
            case "CLEAR_CATEGORIES":
                try {
                    inventory.getCategories().clear();
                } catch (UnsupportedOperationException e) {
                    // an unmodifiable result is also fine
                }
                System.out.println("Cleared copy");
                break;
            case "OUT_OF_STOCK":
                System.out.println("Out of stock: " + inventory.getOutOfStock());
                break;
            case "BY_CATEGORY":
                System.out.println("Quantity by category: " + inventory.quantityByCategory());
                break;
            case "VALUE":
                System.out.println("Total value: " + inventory.totalValue());
                break;
            case "IN_CATEGORY": {
                Map<String, Product> inCategory = inventory.getProductsInCategory(p[1]);
                System.out.println("Category " + p[1] + ": " + inCategory.size());
                for (Product product : inCategory.values()) {
                    System.out.println(product);
                }
                break;
            }
            case "CLEAR_IN_CATEGORY":
                try {
                    inventory.getProductsInCategory(p[1]).clear();
                } catch (UnsupportedOperationException e) {
                    // an unmodifiable result is also fine
                }
                System.out.println("Cleared copy");
                break;
            case "REMOVE":
                System.out.println("Removed: " + inventory.removeProduct(p[1]));
                break;
            case "CHANGE":
                System.out.println("Changed: " + inventory.changeCategory(p[1], p[2]));
                break;
            case "LOW":
                System.out.println("Low stock: " + inventory.lowStockByCategory(Integer.parseInt(p[1])));
                break;
            default:
                System.out.println("Unknown command");
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            if (p[0].equals("END")) break;
            run(p);
        }
    }
}
*/

package Lab_exercises.Lab5B;

import java.util.*;
import java.util.stream.Collectors;

class Product {
    // TODO: fields for the product's data
    private String id;
    private String name;
    private String category;
    private int price;
    private int quantity;

    public Product(String id, String name, String category, int price, int quantity) {
        // TODO
        this.id=id;
        this.name=name;
        this.category=category;
        this.price=price;
        this.quantity=quantity;
    }

    public String getId() {
        // TODO
        return id;
    }

    public String getName() {
        // TODO
        return name;
    }

    public String getCategory() {
        // TODO
        return category;
    }

    public void setCategory(String category){
        this.category = category;
    }

    public int getPrice() {
        // TODO
        return price;
    }

    public int getQuantity() {
        // TODO
        return quantity;
    }

    public void setQuantity(int quantity) {
        // TODO
        this.quantity=quantity;
    }

    @Override
    public String toString() {
        // TODO: ID name [category] price xquantity
        return String.format("%s %s [%s] %d x%d", id, name, category, price, quantity);
    }
}

class Inventory {
    // TODO: choose a collection for the products
    private Map<String, Product> productMap;

    public Inventory() {
        this.productMap = new HashMap<>();
    }

    public boolean addProduct(Product product) {
        // TODO
        if(productMap.get(product.getId()) != null){
            return false;
        }

        productMap.put(product.getId(), product);
//        categoryPrice.put(product.getCategory(), product.getPrice());

        //cleaner way is: return productMap.putIfAbsent(product.getId(), product) == null;
        return true;
    }

    public Product findById(String id) {
        // TODO
        return productMap.get(id);
    }

    public int size() {
        // TODO
        return productMap.size();
    }

    public boolean addStock(String id, int amount) {
        // TODO
        if(productMap.get(id) == null) return false;

        productMap.get(id).setQuantity(productMap.get(id).getQuantity() + amount);
        return true;
    }

    public boolean removeStock(String id, int amount) {
        // TODO
        if(productMap.get(id) == null) return false;
        if(productMap.get(id).getQuantity() < amount) return false;

        productMap.get(id).setQuantity(productMap.get(id).getQuantity() - amount);
        return true;
    }

    public Set<String> getCategories() {
        // TODO
        return productMap.values().stream().map(Product::getCategory).collect(Collectors.toCollection(TreeSet::new)); //auto sorts alphabetically
    }

    public Set<String> getOutOfStock() {
        // TODO
        return productMap.values().stream().filter(p -> p.getQuantity() == 0).map(Product::getId).collect(Collectors.toCollection(TreeSet::new));
    }

    public Map<String, Integer> quantityByCategory() {
        // TODO

        // for each category return the total quantity of its products
        // alphabetical order..
        return productMap.values().stream().collect(Collectors.groupingBy(Product::getCategory, TreeMap::new, Collectors.summingInt(Product::getQuantity)));
    }

    public int totalValue() {
        // TODO
        return productMap.values().stream().mapToInt(p -> p.getPrice() * p.getQuantity()).sum();
    }


    public Map<String, Product> getProductsInCategory(String category){
        List<Product> categoryProducts = productMap.values().stream().filter(p -> p.getCategory().equals(category)).collect(Collectors.toList());
        if(categoryProducts.isEmpty()) return new HashMap<String, Product>();

        Map<String, Product> productsInCategory = new TreeMap<>();
        for(Product p : categoryProducts){
            productsInCategory.put(p.getId(), p);
        }

        return productsInCategory;

        //Map ID
        // with list of products sorted by ID
    }

    public boolean removeProduct(String id){
        if(productMap.get(id) == null) return false;
        productMap.remove(id);
        return true;
    }

    public boolean changeCategory(String id, String newCategory){
        if(productMap.get(id) == null) return false;
        if(productMap.get(id).getCategory().equals(newCategory)) return false;

        productMap.get(id).setCategory(newCategory);

        return true;
    }


    public Map<String, Set<String>> lowStockByCategory(int threshold){
        // returns, for each category, the IDs of the products
        // whose quantity is strictly less than threshold

        Map<String, Set<String>> categoryIdsMap = new TreeMap<>();


        List<Product> productsWithLowQuantity = productMap.values().stream().filter(p-> p.getQuantity() < threshold).collect(Collectors.toList());

        for(Product p : productsWithLowQuantity){
            if(categoryIdsMap.get(p.getCategory()) == null){
                categoryIdsMap.put(p.getCategory(), new TreeSet<>());
                categoryIdsMap.get(p.getCategory()).add(p.getId());
            }
            else{
                categoryIdsMap.get(p.getCategory()).add(p.getId());
            }
        }

        return categoryIdsMap;
    }

}