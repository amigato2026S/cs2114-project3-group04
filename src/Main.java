import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final int MAX_CAPACITY = 10;
    private static final String[] MENU_ITEMS = {
        "Cheeseburger",
        "Bacon Cheeseburger",
        "Veggie Burger",
        "Fries",
        "Coke"
    };

    private PQueue<Order> orderQueue;
    private cookingClass cookingView;
    private Scanner scanner;
    private boolean isRunning;

    public Main() {
        this.orderQueue = new PQueue<>();
        this.cookingView = new cookingClass();
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
    }

    public void start() {
        System.out.println("=== Welcome to Burgeria Simulation ===");

        while (isRunning) {
            System.out.println("------------------------------------");
            System.out.println("1. Add Regular Order");
            System.out.println("2. Add Priority Order");
            System.out.println("3. Cook / Serve Next Order");
            System.out.println("4. Check Kitchen Status");
            System.out.println("5. Exit");
            System.out.print("Enter choice (1-5): ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    promptOrderInput(false);
                    break;
                case "2":
                    promptOrderInput(true);
                    break;
                case "3":
                    handleServeOrder();
                    break;
                case "4":
                    boolean isBusy = cookingView.checkStatus();
                    System.out.println("Kitchen Station Status: " + (isBusy ? "BUSY" : "READY"));
                    if (isBusy && cookingView.getCurrentOrder() != null) {
                        System.out.println("Currently Cooking: " + cookingView.getCurrentOrder().toString());
                    }
                    System.out.println("Pending orders in queue: " + orderQueue.size());
                    System.out.println(orderQueue.toString());
                    break;
                case "5":
                    System.out.println("Exiting Burgeria. Thanks for playing!");
                    isRunning = false;
                    break;
                default:
                    System.out.println("Invalid command. Please enter a number between 1 and 5.");
                    break;
            }
        }
    }

    private void promptOrderInput(boolean isPriority) {
        if (orderQueue.size() >= MAX_CAPACITY) {
            System.out.println("Kitchen is full! Please wait before adding more orders.");
            return;
        }

        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();

        if (name == null || name.trim().isEmpty()) {
            System.out.println("Please enter a valid customer name.");
            return;
        }

        String combinedRecipe = promptMenuSelection();
        if (combinedRecipe == null) {
            return;
        }

        if (isPriority) {
            handlePriorityOrder(name, combinedRecipe);
        } else {
            handleAddOrder(name, combinedRecipe);
        }
    }

    private void displayMenu() {
        System.out.println("\n--- Hokie Burgeria Menu ---");
        for (int i = 0; i < MENU_ITEMS.length; i++) {
            System.out.println((i + 1) + ". " + MENU_ITEMS[i]);
        }
        System.out.println("---------------------------");
    }

    private String promptMenuSelection() {
        List<String> selectedItems = new ArrayList<>();
        displayMenu();

        while (true) {
            System.out.print("Select item (1-" + MENU_ITEMS.length + " or exact name, 'done' to finish): ");
            String choice = scanner.nextLine().trim();

            if (choice.equalsIgnoreCase("done")) {
                if (selectedItems.isEmpty()) {
                    System.out.println("Please select at least one item before finishing.");
                    continue;
                }
                break;
            }

            String matchedItem = matchMenuItem(choice);
            if (matchedItem != null) {
                selectedItems.add(matchedItem);
                System.out.println("  + Added: " + matchedItem + " (Current items: " + selectedItems.size() + ")");
            } else {
                System.out.println("Invalid menu item. Please enter a valid number (1-"
                    + MENU_ITEMS.length + ") or exact menu name.");
            }
        }

        return String.join(", ", selectedItems);
    }

    private String matchMenuItem(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }

        try {
            int index = Integer.parseInt(input) - 1;
            if (index >= 0 && index < MENU_ITEMS.length) {
                return MENU_ITEMS[index];
            }
            return null;
        } catch (NumberFormatException e) {
            
        }

        for (String item : MENU_ITEMS) {
            if (item.equalsIgnoreCase(input)) {
                return item;
            }
        }

        return null;
    }

    // ----------------------------------------------------------
    /**
     * Validates input strings and adds a regular order to the queue.
     * @param customerName the customer's name
     * @param recipe the selected menu items
     * @return true if added successfully, false otherwise
     */
    public boolean handleAddOrder(String customerName, String recipe) {
        if (customerName == null || customerName.trim().isEmpty()) {
            System.out.println("Please enter a valid customer name.");
            return false;
        }

        if (recipe == null || recipe.trim().isEmpty()) {
            System.out.println("Please select at least one valid menu item.");
            return false;
        }

        if (orderQueue.size() >= MAX_CAPACITY) {
            System.out.println("Kitchen is full! Please wait before adding more orders.");
            return false;
        }

        FoodOrder newOrder = new FoodOrder(customerName.trim(), recipe.trim(), false);
        boolean enqueued = orderQueue.offer(newOrder);

        if (!enqueued) {
            System.out.println("Kitchen is full! Please wait before adding more orders.");
            return false;
        }

        System.out.println("Order added successfully for " + customerName.trim() + " [" + recipe.trim() + "].");
        return true;
    }

    public void handlePriorityOrder(String customerName, String recipe) {
        if (customerName == null || customerName.trim().isEmpty()) {
            System.out.println("Please enter a valid customer name.");
            return;
        }

        if (recipe == null || recipe.trim().isEmpty()) {
            System.out.println("Please select at least one valid menu item.");
            return;
        }

        if (orderQueue.size() >= MAX_CAPACITY) {
            System.out.println("Kitchen is full! Please wait before adding more orders.");
            return;
        }

        FoodOrder priorityOrder = new FoodOrder(customerName.trim(), recipe.trim(), true);
        boolean enqueued = orderQueue.offer(priorityOrder);

        if (!enqueued) {
            System.out.println("Kitchen is full! Please wait before adding more orders.");
            return;
        }

        System.out.println("[PRIORITY] Rush order added for " + customerName.trim() + " [" + recipe.trim() + "]!");
    }

    public void handleServeOrder() {
        if (orderQueue.isEmpty() || orderQueue.size() == 0) {
            System.out.println("No orders currently in line.");
            return;
        }

        cookingView.cookNextOrder(orderQueue);
        Order finished = cookingView.finishOrder();

        if (finished != null) {
            finished.serveOrder();
            long seconds = finished.getTime().toSeconds();
            System.out.println("Served: [" + finished.getRecipe() + "] for "
                + finished.getCustomerName() + " (Priority: " + finished.isPriority()
                + ", Wait time: " + seconds + "s)");
        }
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }
}