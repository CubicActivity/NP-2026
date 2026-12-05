/*
Maps, Grouping and Reduce – FINKI Food

Implement FINKI Food, a simple food-ordering app. The app stores restaurants with their menus, accepts orders and prints reports about them.

The task focuses on maps (Map, HashMap, TreeMap, LinkedHashMap), the methods computeIfAbsent and merge, and the Stream API: reduce, flatMap, Collectors.groupingBy.

All prices are in denars and are integers (int).
1. Exceptions

Both are checked exceptions (they extend Exception):

    UnknownRestaurantException(String restaurant) – message: Unknown restaurant: <restaurant>;
    UnknownDishException(String dish, String restaurant) – message: Unknown dish: <dish> in restaurant <restaurant>.

2. Class MenuItem

One dish on the menu. It stores String name, String category and int price. It has the constructor MenuItem(String name, String category, int price) and the methods getName(), getCategory(), getPrice().
3. Class Restaurant

Stores a name and a menu as Map<String, MenuItem> (the key is the dish name). Methods:

    the constructor Restaurant(String name) and getName();
    void addItem(MenuItem item) – adds the dish to the menu. If a dish with the same name already exists, it is replaced by the new one;
    MenuItem getItem(String dish) throws UnknownDishException – returns the dish with the given name. If there is none, throws an exception.

4. Class OrderItem

One line of an order: MenuItem item and int quantity. It has the constructor OrderItem(MenuItem item, int quantity), the methods getItem() and getQuantity(), and the method int getTotal(), which returns price × quantity.
5. Class Order

Stores int id, String customer, String restaurant (the restaurant's name) and List<OrderItem> items. It has the constructor Order(int id, String customer, String restaurant, List<OrderItem> items), the corresponding getters, and:

    int getSubtotal() – the sum of getTotal() over all items. It must be computed with reduce;
    int getItemCount() – the sum of all item quantities, also with reduce;
    int getDeliveryFee() – 100 if subtotal < 1000, otherwise 0 (free delivery);
    int getTotal() – subtotal + deliveryFee;
    toString(): String.format("Order %d | %s | %s | %d items | subtotal: %d | delivery: %d | total: %d", id, customer, restaurant, itemCount, subtotal, deliveryFee, total).

Order items keep a reference to the MenuItem object that was valid when the order was placed. If a dish's price changes later, orders already placed keep the old price.
6. Class FoodApp

Stores the restaurants in a Map<String, Restaurant> and the orders in a list. Implement:

    void addMenuItem(String restaurant, String dish, String category, int price) – adds a dish to the restaurant's menu. If the restaurant does not exist, it is created. Use computeIfAbsent.
    Order placeOrder(int id, String customer, String restaurant, String itemsSpec) throws UnknownRestaurantException, UnknownDishException – creates, stores and returns an order.
    itemsSpec has the format dish:quantity,dish:quantity,..., e.g. Kebapi:2,Coke:1.
    If the same dish appears more than once, the quantities are added up into a single item. Use a LinkedHashMap and merge, so the order of first appearance is kept.
    If the restaurant or any dish does not exist, the matching exception is thrown and the order is not stored.
    void printOrders(OutputStream os) – prints all orders sorted by total (getTotal) descending, then by id ascending.
    Map<String, Integer> revenueByRestaurant() – returns a TreeMap with the revenue (sum of subtotal) of every restaurant, including restaurants without orders (with value 0). Tip: first put 0 for all restaurants, then add with merge(..., Integer::sum).
    Map<String, Integer> dishQuantities() – returns a TreeMap with the total ordered quantity of each dish, by name. The same name in different restaurants counts as the same dish. Tip: flatMap over the items, then groupingBy(..., TreeMap::new, summingInt(...)).
    void printPopularDishes(OutputStream os, int n) – prints the first n dishes from dishQuantities(), sorted by quantity descending, then by name ascending. Format: <dish>: <quantity>.
    void printCustomers(OutputStream os) – for each customer, in alphabetical order, prints: String.format("%s: %d orders, spent: %d, avg: %.2f%n", customer, orderCount, spent, average). Spent is the sum of getTotal() (computed with reduce), and the average is per order. Use groupingBy(Order::getCustomer, TreeMap::new, toList()).

In the printing methods, use a PrintWriter and call flush(), but not close().
7. Test class

The FoodAppTest class is given. Each input line is one command with fields separated by ;:
Command 	Description
MENU;restaurant;dish;category;price 	addMenuItem
ORDER;id;customer;restaurant;items 	placeOrder, prints the order or the exception message
PRINT_ORDERS 	printOrders
REVENUE 	revenueByRestaurant
POPULAR;n 	printPopularDishes
CUSTOMERS 	printCustomers
Example

Input:

MENU;A;Soup;soup;300
MENU;A;Bread;bakery;100
MENU;B;Soup;soup;300
MENU;B;Pie;bakery;400
ORDER;1;mila;A;Soup:2
ORDER;2;mila;B;Soup:2
ORDER;3;nina;A;Bread:3,Soup:1
ORDER;4;nina;B;Pie:1,Bread:1
ORDER;5;ole;B;Pie:1,Soup:1
ORDER;6;ole;A;Bread:1
PRINT_ORDERS
REVENUE
POPULAR;5
CUSTOMERS

Output:

Placed: Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700
Placed: Order 2 | mila | B | 2 items | subtotal: 600 | delivery: 100 | total: 700
Placed: Order 3 | nina | A | 4 items | subtotal: 600 | delivery: 100 | total: 700
Unknown dish: Bread in restaurant B
Placed: Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
Placed: Order 6 | ole | A | 1 items | subtotal: 100 | delivery: 100 | total: 200
=== ORDERS ===
Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700
Order 2 | mila | B | 2 items | subtotal: 600 | delivery: 100 | total: 700
Order 3 | nina | A | 4 items | subtotal: 600 | delivery: 100 | total: 700
Order 6 | ole | A | 1 items | subtotal: 100 | delivery: 100 | total: 200
=== REVENUE ===
A: 1300
B: 1300
=== POPULAR 5 ===
Soup: 6
Bread: 4
Pie: 1
=== CUSTOMERS ===
mila: 2 orders, spent: 1400, avg: 700.00
nina: 1 orders, spent: 700, avg: 700.00
ole: 2 orders, spent: 1000, avg: 500.00

*/

//package Lab_exercises.Lab6A;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class UnknownRestaurantException extends Exception {
    public UnknownRestaurantException(String restaurant) {
        // TODO: порака / message: "Unknown restaurant: <restaurant>"
        super("Unknown restaurant: " + restaurant);
    }
}

class UnknownDishException extends Exception {
    public UnknownDishException(String dish, String restaurant) {
        // TODO: порака / message: "Unknown dish: <dish> in restaurant <restaurant>"
        super("Unknown dish: " + dish + " in restaurant " + restaurant);
    }
}

class MenuItem {
    // TODO: name, category, price
    private String name, category;
    private int price;

    public MenuItem(String name, String category, int price) {
        // TODO
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public MenuItem(MenuItem item) {
        this.name = item.name;
        this.category = item.category;
        this.price = item.price;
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
}

class Restaurant {
    // TODO: name, menu (Map<String, MenuItem>)
    private String name;
    private Map<String, MenuItem> menu;

    public Restaurant(String name) {
        // TODO
        this.name = name;
        this.menu = new HashMap<>();
    }

    public String getName() {
        // TODO
        return name;
    }

    public void addItem(MenuItem item) {
        // TODO
        menu.put(item.getName(), item);
    }

    public MenuItem getItem(String dish) throws UnknownDishException {
        // TODO
        MenuItem d = menu.get(dish);
        if(d == null) throw new UnknownDishException(dish, name);
        return menu.get(dish);
    }
}

class OrderItem {
    // TODO: item, quantity
    private MenuItem item;
    private int quantity;

    public OrderItem(MenuItem item, int quantity) {
        // TODO
        this.item = new MenuItem(item);
        this.quantity = quantity;
    }

    public MenuItem getItem() {
        // TODO
        return item;
    }

    public int getQuantity() {
        // TODO
        return quantity;
    }

    public int getTotal() {
        // TODO
        return item.getPrice() * quantity;
    }
}

class Order {
    // TODO: id, customer, restaurant, items
    private int id;
    private String customer, restaurant;
    private List<OrderItem> items;

    public Order(int id, String customer, String restaurant, List<OrderItem> items) {
        // TODO
        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = new ArrayList<>(items);
    }

    public int getId() {
        // TODO
        return id;
    }

    public String getCustomer() {
        // TODO
        return customer;
    }

    public String getRestaurant() {
        // TODO
        return restaurant;
    }

    public List<OrderItem> getItems() {
        // TODO
        return items;
    }

    public int getSubtotal() {
        // TODO: со reduce / using reduce

        //longer way
//        return items.stream().reduce(0, (sum, item) -> sum + item.getTotal(), Integer::sum);

        //cleaner way
        return items.stream().map(OrderItem::getTotal).reduce(0, Integer::sum);
    }

    public int getItemCount() {
        // TODO: со reduce / using reduce

        //basically just a mapping the value we want to reduce, and reducing with starting integer 0, and accumulator method
        return items.stream().map(OrderItem::getQuantity).reduce(0, Integer::sum);
    }

    public int getDeliveryFee() {
        // TODO
        return getSubtotal() < 1000 ? 100 : 0;
    }

    public int getTotal() {
        // TODO
        return getSubtotal() + getDeliveryFee();
    }

    @Override
    public String toString() {
        // TODO
        return String.format("Order %d | %s | %s | %d items | subtotal: %d | delivery: %d | total: %d", id, customer, restaurant, getItemCount(), getSubtotal(), getDeliveryFee(), getTotal());
    }
}

class FoodApp {
    // TODO: restaurants (Map<String, Restaurant>), orders (List<Order>)
    private Map<String, Restaurant> restaurants;
    private List<Order> orders;

    public FoodApp() {
        this.restaurants = new HashMap<>();
        this.orders = new ArrayList<>();
    }

    public void addMenuItem(String restaurant, String dish, String category, int price) {
        // TODO
        // ko computeIfAbsent za key go zema imeto na restoranot i ako e null, ke napraj nov restoran so dadeniot key
        restaurants.computeIfAbsent(restaurant, Restaurant::new).addItem(new MenuItem(dish, category, price));
    }

    public Order placeOrder(int id, String customer, String restaurantName, String itemsSpec)
            throws UnknownRestaurantException, UnknownDishException {
        // TODO
        Restaurant r = restaurants.get(restaurantName);
        if(r == null) throw new UnknownRestaurantException(restaurantName);

        Map<String, Integer> itemCountMap = new LinkedHashMap<>();

        String [] parts = itemsSpec.split(",");
        for(String item : parts){
            String [] nameQuantity = item.split(":");

            //attributes
            String name = nameQuantity[0];
            int quantity = Integer.parseInt(nameQuantity[1]);

            r.getItem(name); // checks if r has dish else throws UnknownDishException exception
            itemCountMap.merge(name, quantity, Integer::sum);
        }

        List<OrderItem> itemsList = new ArrayList<>();

        for(Map.Entry<String, Integer> s : itemCountMap.entrySet()){
            MenuItem mi = restaurants.get(restaurantName).getItem(s.getKey());
            OrderItem i = new OrderItem(mi, s.getValue());
            itemsList.add(i);
        }

        // accepts a List<OrderItem>
        Order o = new Order(id, customer, restaurantName, itemsList);
        orders.add(o);

        return o;
    }

    public void printOrders(OutputStream os) {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        orders.stream().sorted(Comparator.comparing(Order::getTotal).reversed().thenComparing(Order::getId)).forEach(pw::println);

        pw.flush();
    }

    public Map<String, Integer> revenueByRestaurant() {
        // TODO
        TreeMap<String, Integer> revByRestaurantMap = new TreeMap<>();
        restaurants.keySet().forEach(name -> revByRestaurantMap.put(name, 0));

        for (Order o : orders){
            revByRestaurantMap.merge(o.getRestaurant(), o.getSubtotal(), Integer::sum); // merges subtotal to prev value
        }

        return revByRestaurantMap;

// Slow Approach:
//
//        Map<String, Integer> resRevenue = restaurants.values().stream().collect(Collectors.groupingBy(Restaurant::getName, TreeMap::new, Collectors.summingInt(r -> {
//            int total = 0;
//            for(Order o : orders){
//                if(o.getRestaurant().equals(r.getName())){
//                    total += o.getSubtotal();
//                }
//            }
//            return total;
//        })));
//
//        return resRevenue;
    }
    public Map<String, Integer> dishQuantities() {
        // TODO
        return orders.stream().flatMap(o -> o.getItems().stream()).collect(Collectors.groupingBy(oi -> oi.getItem().getName(), TreeMap::new, Collectors.summingInt(OrderItem::getQuantity)));
    }

    public void printPopularDishes(OutputStream os, int n) {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        dishQuantities().entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey())).limit(n).forEach(e -> pw.println(e.getKey() + ": " + e.getValue()));

        pw.flush();
    }

    public void printCustomers(OutputStream os) {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        Map<String, List<Order>> customerOrdersMap = orders.stream().collect(Collectors.groupingBy(Order::getCustomer, TreeMap::new, Collectors.toList()));

        customerOrdersMap.forEach((customer, ordered) -> {
            int orderCount = ordered.size();
            int spent = ordered.stream().map(Order::getTotal).reduce(0, Integer::sum);
            double average = (double) spent / orderCount;

            pw.print(String.format("%s: %d orders, spent: %d, avg: %.2f%n", customer, orderCount, spent, average));
        });

        pw.flush();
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
