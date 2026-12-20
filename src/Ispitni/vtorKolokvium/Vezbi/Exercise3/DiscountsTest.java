package Ispitni.vtorKolokvium.Vezbi.Exercise3;//package Ispitni.vtorKolokvium.Vezbi.Exercise3;

import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

class Product{
    private int price, discountPrice;

    public Product(int price, int discountPrice) {
        this.price = price;
        this.discountPrice = discountPrice;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(int discountPrice) {
        this.discountPrice = discountPrice;
    }

    public int getDiscountPercent(){
        return (int) 100.0 * (price-discountPrice) / price;
    }
    public int getTotalDiscount(){
        return price-discountPrice;
    }

    @Override
    public String toString() {
        return String.format("%2d%% %d/%d", getDiscountPercent(), discountPrice, price);
    }
}

class Store{
    private String name;
    private List<Product> products;

    public Store(String name, List<Product> products) {
        this.name = name;
        this.products = new ArrayList<>(products);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public double getAverageDiscountPercentage(){
        return products.stream().mapToInt(Product::getDiscountPercent).average().orElse(0);
    }

    public int getTotalDiscount(){
        return products.stream().mapToInt(Product::getTotalDiscount).sum();
    }

    @Override
    public String toString() {
        String res = String.format("%s\nAverage discount: %.1f%%\nTotal discount: %d\n", name, getAverageDiscountPercentage(), getTotalDiscount());

        String productStr = products.stream().sorted(Comparator
                .comparingInt(Product::getDiscountPercent)
                .thenComparing(Product::getTotalDiscount)
                .reversed()) // this reverses both discountPercent & totalDiscount (reverses entire comparator chain)
                // if you want to reverse only totalDiscount, you do .thenComparing( Comparator.comparing(Product::getTotalDiscount).reversed() )
                .map(Product::toString)
                .collect(Collectors.joining("\n"));

        return res + productStr;
//        List<Product> sorted = products.stream()
//                .sorted(Comparator
//                        .comparingDouble(Product::getDiscountPercent)
//                        .thenComparingInt(Product::getTotalDiscount)
//                        .reversed())
//                .collect(Collectors.toList());
//        for (Product product : sorted) {
//            res = res.concat(product + "\n");
//        }
//        return res.substring(0, res.length()-1);

    }
}

class Discounts{
    List<Store> discountStores;

    public Discounts() {
        this.discountStores = new ArrayList<>();
    }

    public int readStores(InputStream inputStream){
        BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        try{
            while((line = br.readLine()) != null){
                if(line.isBlank()) break;
                String [] parts = line.split("\\s+");
                String storeName = parts[0];
                List<Product> storeProducts = new ArrayList<>();

                for(int i=1;i<parts.length;i++){
                    String [] productParts = parts[i].split(":");
                    if(productParts[0].isBlank()) break;
                    int discountPrice = Integer.parseInt((productParts[0]));
                    int regularPrice = Integer.parseInt(productParts[1]);

                    storeProducts.add(new Product(regularPrice, discountPrice));
                }
                Store s = new Store(storeName, storeProducts);
                discountStores.add(s);
            }
        }
        catch (IOException e){}

        return discountStores.size();
    }

    public List<Store> byAverageDiscount(){
        return discountStores.stream().sorted(Comparator.comparingDouble(Store::getAverageDiscountPercentage).reversed().thenComparing(Store::getName)).limit(3).collect(Collectors.toList());
    }

    public List<Store> byTotalDiscount(){
        return discountStores.stream().sorted(Comparator.comparingDouble(Store::getTotalDiscount).thenComparing(Store::getName)).limit(3).collect(Collectors.toList());
    }

}

/**
 * Discounts
 */
public class DiscountsTest {
    public static void main(String[] args) {
        Discounts discounts = new Discounts();
        int stores = discounts.readStores(System.in);
        System.out.println("Stores read: " + stores);
        System.out.println("=== By average discount ===");
        discounts.byAverageDiscount().forEach(System.out::println);
        System.out.println("=== By total discount ===");
        discounts.byTotalDiscount().forEach(System.out::println);
    }
}

// Vashiot kod ovde