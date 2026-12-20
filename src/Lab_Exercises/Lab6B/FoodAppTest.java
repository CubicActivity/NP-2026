package Lab_Exercises.Lab6B;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class UnknownRestaurantException extends Exception {
    public UnknownRestaurantException(String restaurant) {
        super("Unknown restaurant: " + restaurant);
    }
}

class UnknownDishException extends Exception {
    public UnknownDishException(String dish, String restaurant) {
        super("Unknown dish: " + dish + " in restaurant " + restaurant);
    }
}

class MenuItem {
    private final String name;
    private final String category;
    private final int price;

    public MenuItem(String name, String category, int price) {
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }
}

class Restaurant {
    private final String name;
    private final Map<String, MenuItem> menu;

    public Restaurant(String name) {
        this.name = name;
        this.menu = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public void addItem(MenuItem item) {
        menu.put(item.getName(), item);
    }

    public MenuItem getItem(String dish) throws UnknownDishException {
        MenuItem item = menu.get(dish);
        if (item == null) {
            throw new UnknownDishException(dish, name);
        }
        return item;
    }
}

class OrderItem {
    private final MenuItem item;
    private final int quantity;

    public OrderItem(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getTotal() {
        return item.getPrice() * quantity;
    }
}

class Order {
    private final int id;
    private final String customer;
    private final String restaurant;
    private final List<OrderItem> items;

    public Order(int id, String customer, String restaurant, List<OrderItem> items) {
        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = new ArrayList<>(items);
    }

    public int getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public String getRestaurant() {
        return restaurant;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public int getSubtotal() {
        return items.stream()
                .map(OrderItem::getTotal)
                .reduce(0, Integer::sum);
    }

    public int getItemCount() {
        return items.stream()
                .map(OrderItem::getQuantity)
                .reduce(0, Integer::sum);
    }

    public int getDeliveryFee() {
        return getSubtotal() < 1000 ? 100 : 0;
    }

    public int getTotal() {
        return getSubtotal() + getDeliveryFee();
    }

    @Override
    public String toString() {
        return String.format(
                "Order %d | %s | %s | %d items | subtotal: %d | delivery: %d | total: %d",
                id, customer, restaurant, getItemCount(), getSubtotal(), getDeliveryFee(), getTotal());
    }
}

class FoodApp {
    private final Map<String, Restaurant> restaurants;
    private final List<Order> orders;

    public FoodApp() {
        this.restaurants = new HashMap<>();
        this.orders = new ArrayList<>();
    }

    public void addMenuItem(String restaurant, String dish, String category, int price) {
        restaurants
                .computeIfAbsent(restaurant, Restaurant::new)
                .addItem(new MenuItem(dish, category, price));
    }

    public Order placeOrder(int id, String customer, String restaurantName, String itemsSpec)
            throws UnknownRestaurantException, UnknownDishException {

        Restaurant restaurant = restaurants.get(restaurantName);
        if (restaurant == null) {
            throw new UnknownRestaurantException(restaurantName);
        }

        // dish -> total quantity, keeps order of first appearance
        Map<String, Integer> quantities = new LinkedHashMap<>();
        for (String part : itemsSpec.split(",")) {
            String[] nameQuantity = part.split(":");
            quantities.merge(nameQuantity[0], Integer.parseInt(nameQuantity[1]), Integer::sum);
        }

        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            MenuItem menuItem = restaurant.getItem(entry.getKey()); // throws if unknown
            orderItems.add(new OrderItem(menuItem, entry.getValue()));
        }

        // reached only if every dish exists, so a failed order is never stored
        Order order = new Order(id, customer, restaurantName, orderItems);
        orders.add(order);
        return order;
    }

    public void printOrders(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);

        orders.stream()
                .sorted(Comparator.comparingInt(Order::getTotal).reversed()
                        .thenComparingInt(Order::getId))
                .forEach(pw::println);

        pw.flush();
    }

    public Map<String, Integer> revenueByRestaurant() {
        Map<String, Integer> revenue = new TreeMap<>();

        restaurants.keySet().forEach(name -> revenue.put(name, 0));
        orders.forEach(o -> revenue.merge(o.getRestaurant(), o.getSubtotal(), Integer::sum));

        return revenue;
    }

    public Map<String, Integer> dishQuantities() {
        return orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        oi -> oi.getItem().getName(),
                        TreeMap::new,
                        Collectors.summingInt(OrderItem::getQuantity)));
    }

    public void printPopularDishes(OutputStream os, int n) {
        PrintWriter pw = new PrintWriter(os);

        dishQuantities().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .forEach(e -> pw.println(e.getKey() + ": " + e.getValue()));

        pw.flush();
    }

    public void printCustomers(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);

        Map<String, List<Order>> byCustomer = orders.stream()
                .collect(Collectors.groupingBy(Order::getCustomer, TreeMap::new, Collectors.toList()));

        byCustomer.forEach((customer, customerOrders) -> {
            int orderCount = customerOrders.size();
            int spent = customerOrders.stream()
                    .map(Order::getTotal)
                    .reduce(0, Integer::sum);
            double average = (double) spent / orderCount;

            pw.printf("%s: %d orders, spent: %d, avg: %.2f%n", customer, orderCount, spent, average);
        });

        pw.flush();
    }

    // ===================== Part B =====================

    // restaurant -> (category -> revenue), only restaurants that have orders
    public Map<String, Map<String, Integer>> categoryRevenue() {
        Map<String, Map<String, Integer>> result = new TreeMap<>();

        for (Order order : orders) {
            Map<String, Integer> categories =
                    result.computeIfAbsent(order.getRestaurant(), k -> new TreeMap<>());

            for (OrderItem oi : order.getItems()) {
                categories.merge(oi.getItem().getCategory(), oi.getTotal(), Integer::sum);
            }
        }

        return result;
    }

    // true -> free delivery, false -> paid delivery
    public Map<Boolean, List<Order>> partitionByFreeDelivery() {
        return orders.stream()
                .collect(Collectors.partitioningBy(o -> o.getDeliveryFee() == 0));
    }

    // highest total per restaurant; on a tie the lower id wins
    public Map<String, Order> bestOrderPerRestaurant() {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getRestaurant,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        Comparator.comparingInt(Order::getTotal)
                                                .thenComparing(Comparator.comparingInt(Order::getId).reversed())),
                                Optional::get)));
    }

    public Map<String, Integer> spendingByCustomer() {
        return orders.stream()
                .collect(Collectors.toMap(
                        Order::getCustomer,
                        Order::getTotal,
                        Integer::sum,
                        TreeMap::new));
    }

    // restaurant with the largest sum of subtotals for the customer; tie -> alphabetically first
    public Optional<String> favoriteRestaurant(String customer) {
        return orders.stream()
                .filter(o -> o.getCustomer().equals(customer))
                .collect(Collectors.groupingBy(
                        Order::getRestaurant,
                        TreeMap::new,
                        Collectors.summingInt(Order::getSubtotal)))
                .entrySet().stream()
                .max(Map.Entry.<String, Integer>comparingByValue()
                        .thenComparing(Map.Entry.<String, Integer>comparingByKey().reversed()))
                .map(Map.Entry::getKey);
    }
}

class MapUtils {
    public static <K extends Comparable<? super K>, V extends Comparable<? super V>>
    List<Map.Entry<K, V>> topEntries(Map<K, V> map, int n) {
        if (map == null || n < 0) {
            throw new IllegalArgumentException();
        }

        return map.entrySet().stream()
                .sorted(Map.Entry.<K, V>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.<K, V>comparingByKey()))
                .limit(n)
                .collect(Collectors.toList());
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
                case "CATEGORIES":
                    System.out.println("=== CATEGORIES ===");
                    app.categoryRevenue().forEach((restaurant, categories) -> {
                        System.out.println(restaurant);
                        categories.forEach((c, v) -> System.out.printf("  %s: %d%n", c, v));
                    });
                    break;
                case "DELIVERY": {
                    System.out.println("=== DELIVERY ===");
                    Map<Boolean, List<Order>> delivery = app.partitionByFreeDelivery();
                    int income = delivery.get(false).stream().map(Order::getDeliveryFee).reduce(0, Integer::sum);
                    System.out.printf("Free delivery: %d, paid delivery: %d, delivery income: %d%n",
                            delivery.get(true).size(), delivery.get(false).size(), income);
                    break;
                }
                case "BEST_ORDERS":
                    System.out.println("=== BEST_ORDERS ===");
                    app.bestOrderPerRestaurant().forEach((r, o) -> System.out.println(r + " -> " + o));
                    break;
                case "FAVORITE":
                    System.out.println("=== FAVORITE " + parts[1] + " ===");
                    System.out.println(app.favoriteRestaurant(parts[1]).orElse("No orders"));
                    break;
                case "TOP_CUSTOMERS":
                case "TOP_DISHES": {
                    System.out.println("=== " + parts[0] + " " + parts[1] + " ===");
                    Map<String, Integer> source = parts[0].equals("TOP_CUSTOMERS")
                            ? app.spendingByCustomer() : app.dishQuantities();
                    try {
                        MapUtils.topEntries(source, Integer.parseInt(parts[1]))
                                .forEach(e -> System.out.printf("%s: %d%n", e.getKey(), e.getValue()));
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                    }
                    break;
                }
                case "TOP_NULL":
                    System.out.println("=== TOP_NULL ===");
                    try {
                        MapUtils.<String, Integer>topEntries(null, 3);
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                    }
                    break;
                default:
                    System.out.println("Unknown command: " + parts[0]);
            }
        }
    }
}

// kviz B

///*
//In this part you will extend the FINKI Food app you implemented in Part A with more advanced map and collector operations: nested grouping, partitioningBy, maxBy, toMap with a merge function, Optional, and generic methods.
//
//Important: Continue working on your Part A solution. All existing functionality must preserve its original behavior.
//1. Generic class MapUtils
//
//Implement the static generic method:
//
//public static <K extends Comparable<? super K>, V extends Comparable<? super V>>
//List<Map.Entry<K, V>> topEntries(Map<K, V> map, int n)
//
//The method returns at most n entries (Map.Entry) of the map, sorted by value descending, and by key ascending for equal values. If map is null or n < 0, throw IllegalArgumentException. The method must work for any comparable types K and V, not only String and Integer.
//2. New methods in FoodApp
//
//    Map<String, Map<String, Integer>> categoryRevenue() – for each restaurant that has orders, the revenue per dish category (sum of OrderItem.getTotal()). Both the outer and the inner map are TreeMaps.
//    The category is taken from the item's MenuItem, i.e. the one valid when the order was placed.
//    Tip: nested Collectors.groupingBy. Since the restaurant name is in Order and the category is in OrderItem, use flatMap to build pairs (e.g. new AbstractMap.SimpleEntry<>(order.getRestaurant(), item)).
//    Map<Boolean, List<Order>> partitionByFreeDelivery() – splits the orders into those with free delivery (true) and those with paid delivery (false). Use Collectors.partitioningBy.
//    Map<String, Order> bestOrderPerRestaurant() – for each restaurant (TreeMap), returns the order with the highest total (getTotal). On equal totals, the order with the lower id is chosen. Tip: groupingBy with collectingAndThen(maxBy(...), Optional::get).
//    Map<String, Integer> spendingByCustomer() – a TreeMap with the total spent (sum of getTotal) per customer. Use Collectors.toMap with the merge function Integer::sum.
//    Optional<String> favoriteRestaurant(String customer) – the restaurant where the customer spent the most. This is the sum of subtotal (without delivery) of their orders in that restaurant. On a tie, the alphabetically first restaurant is chosen. If the customer has no orders, return Optional.empty().
//
//3. Test class
//
//The FoodAppTest class is given. In addition to the Part A commands, it supports:
//Command 	Description
//CATEGORIES 	categoryRevenue – the restaurant, followed by category: revenue lines
//DELIVERY 	partitionByFreeDelivery – number of orders with free and with paid delivery, and the total delivery income (computed with reduce)
//BEST_ORDERS 	bestOrderPerRestaurant
//FAVORITE;customer 	favoriteRestaurant, or No orders
//TOP_CUSTOMERS;n 	MapUtils.topEntries(spendingByCustomer(), n)
//TOP_DISHES;n 	MapUtils.topEntries(dishQuantities(), n)
//TOP_NULL 	MapUtils.topEntries(null, 3)
//Example
//
//Input:
//
//MENU;A;Soup;soup;300
//MENU;A;Bread;bakery;100
//MENU;B;Soup;soup;300
//MENU;B;Pie;bakery;400
//ORDER;1;mila;A;Soup:2
//ORDER;2;mila;B;Soup:2
//ORDER;3;nina;A;Bread:3,Soup:1
//ORDER;4;nina;B;Pie:1,Bread:1
//ORDER;5;ole;B;Pie:1,Soup:1
//ORDER;6;ole;A;Bread:1
//FAVORITE;mila
//FAVORITE;nina
//FAVORITE;ole
//BEST_ORDERS
//TOP_CUSTOMERS;10
//TOP_DISHES;2
//CATEGORIES
//DELIVERY
//
//Output:
//
//Placed: Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700
//Placed: Order 2 | mila | B | 2 items | subtotal: 600 | delivery: 100 | total: 700
//Placed: Order 3 | nina | A | 4 items | subtotal: 600 | delivery: 100 | total: 700
//Unknown dish: Bread in restaurant B
//Placed: Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
//Placed: Order 6 | ole | A | 1 items | subtotal: 100 | delivery: 100 | total: 200
//=== FAVORITE mila ===
//A
//=== FAVORITE nina ===
//A
//=== FAVORITE ole ===
//B
//=== BEST_ORDERS ===
//A -> Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700
//B -> Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
//=== TOP_CUSTOMERS 10 ===
//mila: 1400
//ole: 1000
//nina: 700
//=== TOP_DISHES 2 ===
//Soup: 6
//Bread: 4
//=== CATEGORIES ===
//A
//  bakery: 400
//  soup: 900
//B
//  bakery: 400
//  soup: 900
//=== DELIVERY ===
//Free delivery: 0, paid delivery: 5, delivery income: 500
//
//For example:
//Input 	Result
//
//MENU;A;Soup;soup;300
//MENU;A;Bread;bakery;100
//MENU;B;Soup;soup;300
//MENU;B;Pie;bakery;400
//ORDER;1;mila;A;Soup:2
//ORDER;2;mila;B;Soup:2
//ORDER;3;nina;A;Bread:3,Soup:1
//ORDER;4;nina;B;Pie:1,Bread:1
//ORDER;5;ole;B;Pie:1,Soup:1
//ORDER;6;ole;A;Bread:1
//FAVORITE;mila
//FAVORITE;nina
//FAVORITE;ole
//BEST_ORDERS
//TOP_CUSTOMERS;10
//TOP_DISHES;2
//CATEGORIES
//DELIVERY
//
//
//
//Placed: Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700
//Placed: Order 2 | mila | B | 2 items | subtotal: 600 | delivery: 100 | total: 700
//Placed: Order 3 | nina | A | 4 items | subtotal: 600 | delivery: 100 | total: 700
//Unknown dish: Bread in restaurant B
//Placed: Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
//Placed: Order 6 | ole | A | 1 items | subtotal: 100 | delivery: 100 | total: 200
//=== FAVORITE mila ===
//A
//=== FAVORITE nina ===
//A
//=== FAVORITE ole ===
//B
//=== BEST_ORDERS ===
//A -> Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700
//B -> Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
//=== TOP_CUSTOMERS 10 ===
//mila: 1400
//ole: 1000
//nina: 700
//=== TOP_DISHES 2 ===
//Soup: 6
//Bread: 4
//=== CATEGORIES ===
//A
//  bakery: 400
//  soup: 900
//B
//  bakery: 400
//  soup: 900
//=== DELIVERY ===
//Free delivery: 0, paid delivery: 5, delivery income: 500
//*/
//
//import java.io.*;
//import java.sql.Array;
//import java.util.*;
//import java.util.stream.Collectors;
//
//class UnknownRestaurantException extends Exception {
//    public UnknownRestaurantException(String restaurant) {
//        // TODO: порака / message: "Unknown restaurant: <restaurant>"
//        super("Unknown restaurant: " + restaurant);
//    }
//}
//
//class UnknownDishException extends Exception {
//    public UnknownDishException(String dish, String restaurant) {
//        // TODO: порака / message: "Unknown dish: <dish> in restaurant <restaurant>"
//        super("Unknown dish: " + dish + " in restaurant " + restaurant);
//    }
//}
//
//
//class MenuItem {
//    // TODO: name, category, price
//    private String name, category;
//    private int price;
//
//    public MenuItem(String name, String category, int price) {
//        // TODO
//        this.name = name;
//        this.category = category;
//        this.price = price;
//    }
//
//    public MenuItem(MenuItem item) {
//        this.name = item.name;
//        this.category = item.category;
//        this.price = item.price;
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
//    public int getPrice() {
//        // TODO
//        return price;
//    }
//}
//
//class Restaurant {
//    // TODO: name, menu (Map<String, MenuItem>)
//    private String name;
//    private Map<String, MenuItem> menu;
//
//    public Restaurant(String name) {
//        // TODO
//        this.name = name;
//        this.menu = new HashMap<>();
//    }
//
//    public String getName() {
//        // TODO
//        return name;
//    }
//
//    public void addItem(MenuItem item) {
//        // TODO
//        menu.put(item.getName(), item);
//    }
//
//    public MenuItem getItem(String dish) throws UnknownDishException {
//        // TODO
//        MenuItem d = menu.get(dish);
//        if(d == null) throw new UnknownDishException(dish, name);
//        return d;
//    }
//}
//
//class OrderItem {
//    // TODO: item, quantity
//    private MenuItem item;
//    private int quantity;
//
//    public OrderItem(MenuItem item, int quantity) {
//        // TODO
//        this.item = new MenuItem(item);
//        this.quantity = quantity;
//    }
//
//    public MenuItem getItem() {
//        // TODO
//        return item;
//    }
//
//    public int getQuantity() {
//        // TODO
//        return quantity;
//    }
//
//    public int getTotal() {
//        // TODO
//        return item.getPrice() * quantity;
//    }
//}
//
//class Order {
//    // TODO: id, customer, restaurant, items
//    private int id;
//    private String customer, restaurant;
//    private List<OrderItem> items;
//
//    public Order(int id, String customer, String restaurant, List<OrderItem> items) {
//        // TODO
//        this.id = id;
//        this.customer = customer;
//        this.restaurant = restaurant;
//        this.items = new ArrayList<>(items);
//    }
//
//    public int getId() {
//        // TODO
//        return id;
//    }
//
//    public String getCustomer() {
//        // TODO
//        return customer;
//    }
//
//    public String getRestaurant() {
//        // TODO
//        return restaurant;
//    }
//
//    public List<OrderItem> getItems() {
//        // TODO
//        return items;
//    }
//
//    public int getSubtotal() {
//        // TODO: со reduce / using reduce
//
//        //longer way
////        return items.stream().reduce(0, (sum, item) -> sum + item.getTotal(), Integer::sum);
//
//        //cleaner way
//        return items.stream().map(OrderItem::getTotal).reduce(0, Integer::sum);
//    }
//
//    public int getItemCount() {
//        // TODO: со reduce / using reduce
//
//        //basically just a mapping the value we want to reduce, and reducing with starting integer 0, and accumulator method
//        return items.stream().map(OrderItem::getQuantity).reduce(0, Integer::sum);
//    }
//
//    public int getDeliveryFee() {
//        // TODO
//        return getSubtotal() < 1000 ? 100 : 0;
//    }
//
//    public int getTotal() {
//        // TODO
//        return getSubtotal() + getDeliveryFee();
//    }
//
//    @Override
//    public String toString() {
//        // TODO
//        return String.format("Order %d | %s | %s | %d items | subtotal: %d | delivery: %d | total: %d", id, customer, restaurant, getItemCount(), getSubtotal(), getDeliveryFee(), getTotal());
//    }
//}
//
//class FoodApp {
//    // TODO: restaurants (Map<String, Restaurant>), orders (List<Order>)
//    private Map<String, Restaurant> restaurants;
//    private List<Order> orders;
//
//    public FoodApp() {
//        this.restaurants = new HashMap<>();
//        this.orders = new ArrayList<>();
//    }
//
//    public void addMenuItem(String restaurant, String dish, String category, int price) {
//        // TODO
//        // ko computeIfAbsent za key go zema imeto na restoranot i ako e null, ke napraj nov restoran so dadeniot key
//        restaurants.computeIfAbsent(restaurant, Restaurant::new).addItem(new MenuItem(dish, category, price));
//    }
//
//    public Order placeOrder(int id, String customer, String restaurantName, String itemsSpec)
//            throws UnknownRestaurantException, UnknownDishException {
//        // TODO
//        Restaurant r = restaurants.get(restaurantName);
//        if(r == null) throw new UnknownRestaurantException(restaurantName);
//
//        Map<String, Integer> itemCountMap = new LinkedHashMap<>();
//
//        String [] parts = itemsSpec.split(",");
//        for(String item : parts){
//            String [] nameQuantity = item.split(":");
//
//            //attributes
//            String name = nameQuantity[0];
//            int quantity = Integer.parseInt(nameQuantity[1]);
//
//            r.getItem(name); // checks if r has dish else throws UnknownDishException exception
//            itemCountMap.merge(name, quantity, Integer::sum);
//        }
//
//        List<OrderItem> itemsList = new ArrayList<>();
//
//        for(Map.Entry<String, Integer> s : itemCountMap.entrySet()){
//            MenuItem mi = restaurants.get(restaurantName).getItem(s.getKey());
//            OrderItem i = new OrderItem(mi, s.getValue());
//            itemsList.add(i);
//        }
//
//        // accepts a List<OrderItem>
//        Order o = new Order(id, customer, restaurantName, itemsList);
//        orders.add(o);
//
//        return o;
//    }
//
//    public void printOrders(OutputStream os) {
//        // TODO
//        PrintWriter pw = new PrintWriter(os);
//
//        orders.stream().sorted(Comparator.comparing(Order::getTotal).reversed().thenComparing(Order::getId)).forEach(pw::println);
//
//        pw.flush();
//    }
//
//    public Map<String, Integer> revenueByRestaurant() {
//        // TODO
//        TreeMap<String, Integer> revByRestaurantMap = new TreeMap<>();
//        restaurants.keySet().forEach(name -> revByRestaurantMap.put(name, 0));
//
//        for (Order o : orders){
//            revByRestaurantMap.merge(o.getRestaurant(), o.getSubtotal(), Integer::sum); // merges subtotal to prev value
//        }
//
//        return revByRestaurantMap;
//
//// Slow Approach:
////
////        Map<String, Integer> resRevenue = restaurants.values().stream().collect(Collectors.groupingBy(Restaurant::getName, TreeMap::new, Collectors.summingInt(r -> {
////            int total = 0;
////            for(Order o : orders){
////                if(o.getRestaurant().equals(r.getName())){
////                    total += o.getSubtotal();
////                }
////            }
////            return total;
////        })));
////
////        return resRevenue;
//    }
//    public Map<String, Integer> dishQuantities() {
//        // TODO
//        return orders.stream().flatMap(o -> o.getItems().stream()).collect(Collectors.groupingBy(oi -> oi.getItem().getName(), TreeMap::new, Collectors.summingInt(OrderItem::getQuantity)));
//    }
//
//    public void printPopularDishes(OutputStream os, int n) {
//        // TODO
//        PrintWriter pw = new PrintWriter(os);
//
//        dishQuantities().entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey())).limit(n).forEach(e -> pw.println(e.getKey() + ": " + e.getValue()));
//
//        pw.flush();
//    }
//
//    public void printCustomers(OutputStream os) {
//        // TODO
//        PrintWriter pw = new PrintWriter(os);
//
//        Map<String, List<Order>> customerOrdersMap = orders.stream().collect(Collectors.groupingBy(Order::getCustomer, TreeMap::new, Collectors.toList()));
//
//        customerOrdersMap.forEach((customer, ordered) -> {
//            int orderCount = ordered.size();
//            int spent = ordered.stream().map(Order::getTotal).reduce(0, Integer::sum);
//            double average = (double) spent / orderCount;
//
//            pw.print(String.format("%s: %d orders, spent: %d, avg: %.2f%n", customer, orderCount, spent, average));
//        });
//
//        pw.flush();
//    }
//
//    // NEW (Дел Б / Part B)
//
//    // for each restaurant that has orders, the revenue per dish category
//    public Map<String, Map<String, Integer>> categoryRevenue() {
//        // TODO
//        Map<String, Map<String, Integer>> categoryRevenueMap = new TreeMap<>();
//
//        for(Order o : orders){
//            // dish category : revenue inner map
//
//            if(categoryRevenueMap.get(o.getRestaurant()) == null){
//                categoryRevenueMap.put(o.getRestaurant(), new TreeMap<String, Integer>());
//            }
//
//            for(OrderItem oi : o.getItems()){
//                if(categoryRevenueMap.get(o.getRestaurant()).get(oi.getItem().getCategory()) == null) categoryRevenueMap.get(o.getRestaurant()).put(oi.getItem().getCategory(), oi.getTotal());
//                else {
//                    categoryRevenueMap.get(o.getRestaurant()).put(oi.getItem().getCategory(), categoryRevenueMap.get(o.getRestaurant()).get(oi.getItem().getCategory()) + oi.getTotal());
//                }
//            }
//
////            new AbstractMap.SimpleEntry<>(o.getRestaurant(), item)
//        }
//
//        return categoryRevenueMap;
//    }
//
//    // NEW
//    public Map<Boolean, List<Order>> partitionByFreeDelivery() {
//        // TODO
//        Map<Boolean, List<Order>> result = new HashMap<>();
//
//        result = orders.stream().collect(Collectors.partitioningBy(o -> o.getDeliveryFee() == 0));
//
//
////        List<Order> paidDelivery = orders.stream().filter(o -> o.getDeliveryFee() != 0).collect(Collectors.toList());
////        result.put(true, new ArrayList<>());
////        result.put(false, new ArrayList<>());
//
//        return result;
//    }
//
//    // NEW
//    public Map<String, Order> bestOrderPerRestaurant() {
//        // TODO
//
//        Map<String, Order> RestaurantHighestTotalOrderMap = new TreeMap<>();
//
//        // initializes each exisitng restaurant in the map with null max order
//        for(Restaurant r : restaurants.values()){
//            RestaurantHighestTotalOrderMap.put(r.getName(), new Order(-1, "l", "l" , new ArrayList<>()));
//        }
//
//
//        // for each existing restaurant we have a order with a id = -1
//        for(Order o : orders){
//            String res = o.getRestaurant();
//
//            // if restaurant exists even with null order list
//            if(RestaurantHighestTotalOrderMap.get(res) != null){
//                if(RestaurantHighestTotalOrderMap.get(res).getId() == -1){
//                    RestaurantHighestTotalOrderMap.put(res, o);
//                }
//                else // check if its total is > previous total in the map
//                {
//                    if(o.getTotal() > RestaurantHighestTotalOrderMap.get(res).getTotal()){
//                        RestaurantHighestTotalOrderMap.put(res, o);
//                    }
//                }
//            }
//        }
//
//        for(String e : RestaurantHighestTotalOrderMap.keySet()){
//            if(RestaurantHighestTotalOrderMap.get(e).getId() == -1){
//                RestaurantHighestTotalOrderMap.remove(e);
//            }
//        }
//
//        return RestaurantHighestTotalOrderMap;
//    }
//
//    // NEW
//    public Map<String, Integer> spendingByCustomer() {
//        // TODO
//        Map<String, Integer> customerSpendingMap = new TreeMap<>();
//
//        customerSpendingMap = orders.stream().map(o -> Map.entry(o.getCustomer(), o.getTotal())).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, Integer::sum));
//
//
//        return customerSpendingMap;
//    }
//
//    // NEW
//    public Optional<String> favoriteRestaurant(String customer) {
//        // TODO
//
////        List<Order> customerOrders =
//        return orders.stream().filter(o -> o.getCustomer().equals(customer)).max(Comparator.comparing(Order::getSubtotal)).map(Order::getRestaurant).stream().findFirst();
//    }
//}
//
//
//class MapUtils {
//    public static <K extends Comparable<? super K>, V extends Comparable<? super V>>
//    List<Map.Entry<K, V>> topEntries(Map<K, V> map, int n) {
//        // TODO
//
//        if(map == null || n < 0 ) throw new IllegalArgumentException();
//
//
//        return map.entrySet().stream().sorted(Map.Entry.<K,V>comparingByValue(Comparator.reverseOrder()).thenComparing(Map.Entry.comparingByKey())).limit(n).collect(Collectors.toList());
//    }
//}
//
//
////public
//class FoodAppTest {
//    public static void main(String[] args) throws IOException {
//        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
//        FoodApp app = new FoodApp();
//        String line;
//        while ((line = br.readLine()) != null) {
//            line = line.trim();
//            if (line.isEmpty()) continue;
//            String[] parts = line.split(";");
//            switch (parts[0]) {
//                case "MENU":
//                    app.addMenuItem(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]));
//                    break;
//                case "ORDER":
//                    try {
//                        Order order = app.placeOrder(Integer.parseInt(parts[1]), parts[2], parts[3], parts[4]);
//                        System.out.println("Placed: " + order);
//                    } catch (UnknownRestaurantException | UnknownDishException e) {
//                        System.out.println(e.getMessage());
//                    }
//                    break;
//                case "PRINT_ORDERS":
//                    System.out.println("=== ORDERS ===");
//                    app.printOrders(System.out);
//                    break;
//                case "REVENUE":
//                    System.out.println("=== REVENUE ===");
//                    app.revenueByRestaurant().forEach((r, v) -> System.out.printf("%s: %d%n", r, v));
//                    break;
//                case "POPULAR":
//                    System.out.println("=== POPULAR " + parts[1] + " ===");
//                    app.printPopularDishes(System.out, Integer.parseInt(parts[1]));
//                    break;
//                case "CUSTOMERS":
//                    System.out.println("=== CUSTOMERS ===");
//                    app.printCustomers(System.out);
//                    break;
//                case "CATEGORIES":
//                    System.out.println("=== CATEGORIES ===");
//                    app.categoryRevenue().forEach((restaurant, categories) -> {
//                        System.out.println(restaurant);
//                        categories.forEach((c, v) -> System.out.printf("  %s: %d%n", c, v));
//                    });
//                    break;
//                case "DELIVERY": {
//                    System.out.println("=== DELIVERY ===");
//                    Map<Boolean, List<Order>> delivery = app.partitionByFreeDelivery();
//                    int income = delivery.get(false).stream().map(Order::getDeliveryFee).reduce(0, Integer::sum);
//                    System.out.printf("Free delivery: %d, paid delivery: %d, delivery income: %d%n",
//                            delivery.get(true).size(), delivery.get(false).size(), income);
//                    break;
//                }
//                case "BEST_ORDERS":
//                    System.out.println("=== BEST_ORDERS ===");
//                    app.bestOrderPerRestaurant().forEach((r, o) -> System.out.println(r + " -> " + o));
//                    break;
//                case "FAVORITE":
//                    System.out.println("=== FAVORITE " + parts[1] + " ===");
//                    System.out.println(app.favoriteRestaurant(parts[1]).orElse("No orders"));
//                    break;
//                case "TOP_CUSTOMERS":
//                case "TOP_DISHES": {
//                    System.out.println("=== " + parts[0] + " " + parts[1] + " ===");
//                    Map<String, Integer> source = parts[0].equals("TOP_CUSTOMERS")
//                            ? app.spendingByCustomer() : app.dishQuantities();
//                    try {
//                        MapUtils.topEntries(source, Integer.parseInt(parts[1]))
//                                .forEach(e -> System.out.printf("%s: %d%n", e.getKey(), e.getValue()));
//                    } catch (IllegalArgumentException e) {
//                        System.out.println("IllegalArgumentException");
//                    }
//                    break;
//                }
//                case "TOP_NULL":
//                    System.out.println("=== TOP_NULL ===");
//                    try {
//                        MapUtils.<String, Integer>topEntries(null, 3);
//                    } catch (IllegalArgumentException e) {
//                        System.out.println("IllegalArgumentException");
//                    }
//                    break;
//                default:
//                    System.out.println("Unknown command: " + parts[0]);
//            }
//        }
//    }
//}
//
//
