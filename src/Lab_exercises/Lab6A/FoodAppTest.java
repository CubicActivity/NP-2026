package Lab_exercises.Lab6A;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class UnknownRestaurantException extends Exception {
    public UnknownRestaurantException(String restaurant) {
        // TODO: порака / message: "Unknown restaurant: <restaurant>"
    }
}

class UnknownDishException extends Exception {
    public UnknownDishException(String dish, String restaurant) {
        // TODO: порака / message: "Unknown dish: <dish> in restaurant <restaurant>"
    }
}

class MenuItem {
    // TODO: name, category, price

    public MenuItem(String name, String category, int price) {
        // TODO
    }

    public String getName() {
        // TODO
        return null;
    }

    public String getCategory() {
        // TODO
        return null;
    }

    public int getPrice() {
        // TODO
        return 0;
    }
}

class Restaurant {
    // TODO: name, menu (Map<String, MenuItem>)

    public Restaurant(String name) {
        // TODO
    }

    public String getName() {
        // TODO
        return null;
    }

    public void addItem(MenuItem item) {
        // TODO
    }

    public MenuItem getItem(String dish) throws UnknownDishException {
        // TODO
        return null;
    }
}

class OrderItem {
    // TODO: item, quantity

    public OrderItem(MenuItem item, int quantity) {
        // TODO
    }

    public MenuItem getItem() {
        // TODO
        return null;
    }

    public int getQuantity() {
        // TODO
        return 0;
    }

    public int getTotal() {
        // TODO
        return 0;
    }
}

class Order {
    // TODO: id, customer, restaurant, items

    public Order(int id, String customer, String restaurant, List<OrderItem> items) {
        // TODO
    }

    public int getId() {
        // TODO
        return 0;
    }

    public String getCustomer() {
        // TODO
        return null;
    }

    public String getRestaurant() {
        // TODO
        return null;
    }

    public List<OrderItem> getItems() {
        // TODO
        return null;
    }

    public int getSubtotal() {
        // TODO: со reduce / using reduce
        return 0;
    }

    public int getItemCount() {
        // TODO: со reduce / using reduce
        return 0;
    }

    public int getDeliveryFee() {
        // TODO
        return 0;
    }

    public int getTotal() {
        // TODO
        return 0;
    }

    @Override
    public String toString() {
        // TODO
        return "";
    }
}

class FoodApp {
    // TODO: restaurants (Map<String, Restaurant>), orders (List<Order>)

    public void addMenuItem(String restaurant, String dish, String category, int price) {
        // TODO
    }

    public Order placeOrder(int id, String customer, String restaurantName, String itemsSpec)
            throws UnknownRestaurantException, UnknownDishException {
        // TODO
        return null;
    }

    public void printOrders(OutputStream os) {
        // TODO
    }

    public Map<String, Integer> revenueByRestaurant() {
        // TODO
        return new TreeMap<>();
    }

    public Map<String, Integer> dishQuantities() {
        // TODO
        return new TreeMap<>();
    }

    public void printPopularDishes(OutputStream os, int n) {
        // TODO
    }

    public void printCustomers(OutputStream os) {
        // TODO
    }
}

public class FoodAppTest {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        FoodApp app = new FoodApp();
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(";");
            switch (parts[0]) {
                case "MENU":
                    app.addMenuItem(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]));
                    break;
                case "ORDER":
                    try {
                        Order order = app.placeOrder(Integer.parseInt(parts[1]), parts[2], parts[3], parts[4]);
                        System.out.println("Placed: " + order);
                    } catch (UnknownRestaurantException | UnknownDishException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "PRINT_ORDERS":
                    System.out.println("=== ORDERS ===");
                    app.printOrders(System.out);
                    break;
                case "REVENUE":
                    System.out.println("=== REVENUE ===");
                    app.revenueByRestaurant().forEach((r, v) -> System.out.printf("%s: %d%n", r, v));
                    break;
                case "POPULAR":
                    System.out.println("=== POPULAR " + parts[1] + " ===");
                    app.printPopularDishes(System.out, Integer.parseInt(parts[1]));
                    break;
                case "CUSTOMERS":
                    System.out.println("=== CUSTOMERS ===");
                    app.printCustomers(System.out);
                    break;
                default:
                    System.out.println("Unknown command: " + parts[0]);
            }
        }
    }
}
