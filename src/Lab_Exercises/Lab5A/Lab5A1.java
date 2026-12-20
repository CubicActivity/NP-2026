// Kviz A
//package Lab_exercises.Lab5A;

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
//    private Map<String, Integer> categoryPrice;

    public Inventory() {
        this.productMap = new HashMap<>();
//        this.categoryPrice = new HashMap<>();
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
}

//Kviz B preparation
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//class Product {
//    // TODO: fields for the product's data
//    private String id;
//    private String name;
//    private String category;
//    private int price;
//    private int quantity;
//
//    public Product(String id, String name, String category, int price, int quantity) {
//        // TODO
//        this.id=id;
//        this.name=name;
//        this.category=category;
//        this.price=price;
//        this.quantity=quantity;
//    }
//
//    public String getId() {
//        // TODO
//        return id;
//    }
//
//    public String getName() {
//        // TODO
//        return name;
//    }
//
//    public String getCategory() {
//        // TODO
//        return category;
//    }
//
//    public void setCategory(String category){
//        this.category = category;
//    }
//
//    public int getPrice() {
//        // TODO
//        return price;
//    }
//
//    public int getQuantity() {
//        // TODO
//        return quantity;
//    }
//
//    public void setQuantity(int quantity) {
//        // TODO
//        this.quantity=quantity;
//    }
//
//    @Override
//    public String toString() {
//        // TODO: ID name [category] price x quantity
//        return String.format("%s %s [%s] %d x%d", id, name, category, price, quantity);
//    }
//}
//
//class Inventory {
//    // TODO: choose a collection for the products
//    private Map<String, Product> productMap;
//
//    public Inventory() {
//        this.productMap = new HashMap<>();
//    }
//
//    public boolean addProduct(Product product) {
//        // TODO
//        if(productMap.get(product.getId()) != null){
//            return false;
//        }
//        productMap.put(product.getId(), product);
//        //cleaner way is: return productMap.putIfAbsent(product.getId(), product) == null;
//        return true;
//    }
//
//    public boolean removeProduct(String id){
//        if(productMap.get(id) == null) return false;
//        productMap.remove(id);
//        return true;
//    }
//
//    public boolean changeCategory(String id, String newCategory){
//        if(productMap.get(id) == null) return false;
//        if(productMap.get(id).getCategory().equals(newCategory)) return false;
//        productMap.get(id).setCategory(newCategory);
//        return true;
//    }
//
//    public Map<String, Set<String>> lowStock(int threshold){
//        Map<String, Set<String>> categoryIdsMap = new TreeMap<>();
//
//        for(String id : productMap.keySet()){
//            Product p = productMap.get(id);
//            if(p.getQuantity() < threshold){
//                if(categoryIdsMap.get(p.getCategory()) == null){
//                    Set<String> temp = new TreeSet<>();
//                    temp.add(p.getId());
//                    categoryIdsMap.put(p.getCategory(), new TreeSet<>(temp));
//
//                }
//                else{
//                    Set<String> temp = categoryIdsMap.get(p.getCategory());
//                    temp.add(p.getId());
//                    categoryIdsMap.put(p.getCategory(), new TreeSet<>(temp));
//
//                }
//            }
//        }
//
//        return categoryIdsMap;
//    }
//
//    public Product findById(String id) {
//        // TODO
//        return productMap.get(id);
//    }
//
//    public int size() {
//        // TODO
//        return productMap.size();
//    }
//
//    public boolean addStock(String id, int amount) {
//        // TODO
//        if(productMap.get(id) == null) return false;
//
//        productMap.get(id).setQuantity(productMap.get(id).getQuantity() + amount);
//        return true;
//    }
//
//    public boolean removeStock(String id, int amount) {
//        // TODO
//        if(productMap.get(id) == null) return false;
//        if(productMap.get(id).getQuantity() < amount) return false;
//
//        productMap.get(id).setQuantity(productMap.get(id).getQuantity() - amount);
//        return true;
//    }
//
//    public Set<String> getCategories() {
//        // TODO
//        return productMap.values().stream().map(Product::getCategory).collect(Collectors.toCollection(TreeSet::new)); //auto sorts alphabetically
//    }
//
//    public Set<String> getOutOfStock() {
//        // TODO
//        return productMap.values().stream().filter(p -> p.getQuantity() == 0).map(Product::getId).collect(Collectors.toCollection(TreeSet::new));
//    }
//
//    public Map<String, Integer> quantityByCategory() {
//        // TODO
//
//        // for each category return the total quantity of its products
//        // alphabetical order..
//        return productMap.values().stream().collect(Collectors.groupingBy(Product::getCategory, TreeMap::new, Collectors.summingInt(Product::getQuantity)));
//    }
//
//    public int totalValue() {
//        // TODO
//        return productMap.values().stream().mapToInt(p -> p.getPrice() * p.getQuantity()).sum();
//    }
//}