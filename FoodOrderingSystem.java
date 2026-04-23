import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

abstract class FoodItem {
    private int itemId;
    private String name;
    private double price;
    private int quantity;

    public FoodItem(int itemId, String name, double price, int quantity) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getItemId()         { return itemId; }
    public String getName()        { return name; }
    public double getPrice()       { return price; }
    public int getQuantity()       { return quantity; }
    public void setQuantity(int q) { this.quantity = q; }

    public abstract String getDescription();

    public double calculateCost(int qty) {
        return price * qty;
    }

    @Override
    public String toString() {
        return String.format("[%d] %-22s %.0f Tk  | %s", itemId, name, price, getDescription());
    }
}

class Burger extends FoodItem {
    private String pattyType;

    public Burger(int itemId, String name, double price, int quantity, String pattyType) {
        super(itemId, name, price, quantity);
        this.pattyType = pattyType;
    }

    public String getPattyType() { return pattyType; }

    @Override
    public String getDescription() {
        return "Burger | Patty: " + pattyType;
    }
}

class Pizza extends FoodItem {
    private int size;

    public Pizza(int itemId, String name, double price, int quantity, int size) {
        super(itemId, name, price, quantity);
        this.size = size;
    }

    public int getSize() { return size; }

    @Override
    public String getDescription() {
        return "Pizza | Size: " + size + "\"";
    }

    // FIX: surcharge is a one-time flat fee, not multiplied per quantity
    @Override
    public double calculateCost(int qty) {
        double surcharge = (size >= 12) ? 50.0 : 0.0;
        return (getPrice() * qty) + surcharge;
    }
}

class Drink extends FoodItem {
    private int volumeMl;

    public Drink(int itemId, String name, double price, int quantity, int volumeMl) {
        super(itemId, name, price, quantity);
        this.volumeMl = volumeMl;
    }

    public int getVolumeMl() { return volumeMl; }

    @Override
    public String getDescription() {
        return "Drink | Volume: " + volumeMl + " ml";
    }
}

class Customer {
    private static int idCounter = 100;
    private int customerId;
    private String name;
    private String phone;

    public Customer(String name, String phone) {
        this.customerId = ++idCounter;
        this.name = name;
        this.phone = phone;
    }

    public int    getCustomerId() { return customerId; }
    public String getName()       { return name; }
    public String getPhone()      { return phone; }

    @Override
    public String toString() {
        return String.format("Customer #%d | %s | %s", customerId, name, phone);
    }
}

class OrderItem {
    private FoodItem foodItem;
    private int orderedQty;

    public OrderItem(FoodItem foodItem, int orderedQty) {
        this.foodItem   = foodItem;
        this.orderedQty = orderedQty;
    }

    public FoodItem getFoodItem()   { return foodItem; }
    public int      getOrderedQty() { return orderedQty; }

    public double getLineTotal() {
        return foodItem.calculateCost(orderedQty);
    }

    @Override
    public String toString() {
        return String.format("  %-24s x%d  @ %.0f Tk each  =  %.0f Tk",
            foodItem.getName(), orderedQty, foodItem.getPrice(), getLineTotal());
    }
}

class Order {
    private static int orderCounter = 1000;
    private int orderId;
    private Customer customer;
    private List<OrderItem> items;

    public Order(Customer customer) {
        this.orderId  = ++orderCounter;
        this.customer = customer;
        this.items    = new ArrayList<>();
    }

    public void addItem(FoodItem food, int qty) {
        // FIX: check stock availability before adding
        if (qty > food.getQuantity()) {
            System.out.println("Sorry, only " + food.getQuantity()
                + " unit(s) available for '" + food.getName() + "'.");
            return;
        }
        // Deduct stock
        food.setQuantity(food.getQuantity() - qty);
        items.add(new OrderItem(food, qty));
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem oi : items) total += oi.getLineTotal();
        return total;
    }

    public void printSummary() {
        // FIX: guard against empty orders
        if (isEmpty()) {
            System.out.println("\nNo items in order. Order not placed.");
            return;
        }
        System.out.println("\n========================================");
        System.out.println("           ORDER SUMMARY");
        System.out.println("========================================");
        System.out.printf(" Order ID  : #%d%n", orderId);
        System.out.printf(" Customer  : %s (ID: %d)%n", customer.getName(), customer.getCustomerId());
        System.out.println("----------------------------------------");
        System.out.println(" Items:");
        for (OrderItem oi : items) System.out.println(oi);
        System.out.println("----------------------------------------");
        System.out.printf(" TOTAL BILL:                 %.0f Taka%n", calculateTotal());
        System.out.println("========================================\n");
    }
}

class Menu {
    private List<FoodItem> items = new ArrayList<>();

    public Menu() {
        items.add(new Burger(1, "Classic Beef Burger",   650, 50, "Beef"));
        items.add(new Burger(2, "Crispy Chicken Burger", 720, 40, "Chicken"));
        items.add(new Burger(3, "Veggie Burger",         600, 30, "Veggie"));
        items.add(new Pizza (4, "Margherita Pizza",      880, 30, 10));
        items.add(new Pizza (5, "Pepperoni Pizza",      1050, 25, 12));
        items.add(new Pizza (6, "BBQ Chicken Pizza",    1100, 20, 12));
        items.add(new Drink (7, "Cola",                  220, 100, 330));
        items.add(new Drink (8, "Orange Juice",          270, 80,  250));
        items.add(new Drink (9, "Water Bottle",          110, 120, 500));
    }

    public void displayMenu() {
        System.out.println("\n==================== MENU ====================");
        System.out.printf("%-4s %-24s %-10s %s%n", "ID", "Name", "Price", "Details");
        System.out.println("----------------------------------------------");
        for (FoodItem item : items) System.out.println(item);
        System.out.println("==============================================\n");
    }

    public FoodItem findById(int id) {
        for (FoodItem item : items) if (item.getItemId() == id) return item;
        return null;
    }
}

public class FoodOrderingSystem {

    public static void main(String[] args) {
        Scanner sc   = new Scanner(System.in);
        Menu    menu = new Menu();

        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║     FOOD ORDERING SYSTEM         ║");
        System.out.println("╚══════════════════════════════════╝");

        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Register & Place Order");
            System.out.println("2. View Menu");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            switch (sc.nextLine().trim()) {
                case "1": placeOrder(sc, menu); break;
                case "2": menu.displayMenu();   break;
                case "3": System.out.println("Thank you! Goodbye."); running = false; break;
                default:  System.out.println("Invalid option. Please try again.");
            }
        }
        sc.close();
    }

    private static void placeOrder(Scanner sc, Menu menu) {
        System.out.println("\n--- CUSTOMER REGISTRATION ---");
        System.out.print("Enter your name  : ");
        String name = sc.nextLine().trim();
        System.out.print("Enter your phone : ");
        String phone = sc.nextLine().trim();

        Customer customer = new Customer(name, phone);
        System.out.println("Registered! " + customer);

        Order order = new Order(customer);
        menu.displayMenu();

        while (true) {
            System.out.print("Enter Item ID to add (or 0 to finish): ");
            int id;
            try {
                id = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            if (id == 0) break;

            FoodItem selected = menu.findById(id);
            if (selected == null) { System.out.println("Item not found. Try again."); continue; }

            System.out.print("Enter quantity for '" + selected.getName() + "': ");
            int qty;
            try {
                qty = Integer.parseInt(sc.nextLine().trim());
                if (qty <= 0) { System.out.println("Quantity must be positive."); continue; }
            } catch (NumberFormatException e) {
                System.out.println("Invalid quantity.");
                continue;
            }

            order.addItem(selected, qty);
            System.out.println("Added: " + selected.getName() + " x" + qty);
        }

        order.printSummary();
    }
}