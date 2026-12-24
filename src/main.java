
import model.Item;
import service.ItemService;
import service.MatchingService;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final ItemService itemService = new ItemService();

    private static final MatchingService matchingService =
            new MatchingService();

    public static void main(String[] args) {

        boolean running = true;

        System.out.println("================================");
        System.out.println("       WELCOME TO FINDBACK");
        System.out.println("  Smart Campus Lost & Found");
        System.out.println("================================");

        while (running) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Report a Lost Item");
            System.out.println("2. Report a Found Item");
            System.out.println("3. View All Items");
            System.out.println("4. Search Item by ID");
            System.out.println("5. Find Matching Items");
            System.out.println("6. Exit");

            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    reportLostItem();
                    break;

                case "2":
                    reportFoundItem();
                    break;

                case "3":
                    itemService.displayAllItems();
                    break;

                case "4":
                    searchItem();
                    break;

                case "5":
                    matchingService.findMatches(
                            itemService.getAllItems()
                    );
                    break;

                case "6":
                    running = false;
                    System.out.println(
                            "Thank you for using FindBack!"
                    );
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Try again."
                    );
            }
        }

        scanner.close();
    }

    private static void reportLostItem() {

        System.out.println("\n--- REPORT LOST ITEM ---");

        System.out.print("Item name: ");
        String name = scanner.nextLine();

        System.out.print("Category: ");
        String category = scanner.nextLine();

        System.out.print("Last seen location: ");
        String location = scanner.nextLine();

        System.out.print("Date (YYYY-MM-DD): ");

        LocalDate date = LocalDate.parse(scanner.nextLine());

        System.out.print("Description: ");
        String description = scanner.nextLine();

        System.out.print("Contact information: ");
        String contact = scanner.nextLine();

        itemService.registerLostItem(
                name,
                category,
                location,
                date,
                description,
                contact
        );
    }

    private static void reportFoundItem() {

        System.out.println("\n--- REPORT FOUND ITEM ---");

        System.out.print("Item name: ");
        String name = scanner.nextLine();

        System.out.print("Category: ");
        String category = scanner.nextLine();

        System.out.print("Found location: ");
        String location = scanner.nextLine();

        System.out.print("Date (YYYY-MM-DD): ");

        LocalDate date = LocalDate.parse(scanner.nextLine());

        System.out.print("Description: ");
        String description = scanner.nextLine();

        System.out.print("Finder contact: ");
        String contact = scanner.nextLine();

        itemService.registerFoundItem(
                name,
                category,
                location,
                date,
                description,
                contact
        );
    }

    private static void searchItem() {

        System.out.print("\nEnter Item ID: ");

        String itemId = scanner.nextLine();

        Item item = itemService.searchItemById(itemId);

        if (item != null) {

            System.out.println("\nItem found!");

            item.displayDetails();

        } else {

            System.out.println("\nItem not found.");
        }
    }
}
