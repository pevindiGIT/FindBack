
import model.ClaimStatus;
import model.Item;
import model.ItemStatus;
import service.ClaimService;
import service.ItemService;
import service.MatchingService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final ItemService itemService = new ItemService();

    private static final ClaimService claimService =
            new ClaimService(itemService);

    // shortcut: hardcoded admin password, replace with real auth if needed
    private static final String ADMIN_PASSWORD = "admin123";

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
            System.out.println("6. Claim a Found Item");
            System.out.println("7. Admin Menu");
            System.out.println("8. Exit");

            String choice = readChoice(8);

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
                    submitClaim();
                    break;

                case "7":
                    adminMenu();
                    break;

                case "8":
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

    // ---------- Input helpers ----------

    private static String readLine() {

        if (!scanner.hasNextLine()) {
            System.out.println("\nInput closed. Exiting FindBack.");
            System.exit(0);
        }

        return scanner.nextLine().trim();
    }

    private static String readText(String prompt) {

        while (true) {
            System.out.print(prompt);
            String value = readLine();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("Input cannot be empty. Try again.");
        }
    }

    private static LocalDate readDate(String prompt) {

        while (true) {
            try {
                return LocalDate.parse(readText(prompt));
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date. Use YYYY-MM-DD (e.g. 2026-03-15)."
                );
            }
        }
    }

    // Returns the choice as a string "1".."max"
    private static String readChoice(int max) {

        while (true) {
            System.out.print("Enter your choice (1-" + max + "): ");
            String input = readLine();

            try {
                int number = Integer.parseInt(input);

                if (number >= 1 && number <= max) {
                    return String.valueOf(number);
                }
            } catch (NumberFormatException e) {
                // fall through to the error message
            }

            System.out.println("Please enter a number from 1 to " + max + ".");
        }
    }

    // Asks until the input matches the ID pattern, e.g. FB\\d+
    private static String readId(String prompt, String pattern) {

        while (true) {
            String id = readText(prompt).toUpperCase();

            if (id.matches(pattern)) {
                return id;
            }

            System.out.println("Invalid ID format. Try again.");
        }
    }

    private static void reportLostItem() {

        System.out.println("\n--- REPORT LOST ITEM ---");

        String name = readText("Item name: ");

        String category = readText("Category: ");

        String location = readText("Last seen location: ");

        LocalDate date = readDate("Date (YYYY-MM-DD): ");

        String description = readText("Description: ");

        String contact = readText("Contact information: ");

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

        String name = readText("Item name: ");

        String category = readText("Category: ");

        String location = readText("Found location: ");

        LocalDate date = readDate("Date (YYYY-MM-DD): ");

        String description = readText("Description: ");

        String contact = readText("Finder contact: ");

        itemService.registerFoundItem(
                name,
                category,
                location,
                date,
                description,
                contact
        );
    }

    private static void submitClaim() {

        System.out.println("\n--- CLAIM A FOUND ITEM ---");

        String itemId = readId("Found item ID (e.g. FB001): ", "FB\\d+");

        String name = readText("Your name: ");

        String contact = readText("Your contact: ");

        String proof = readText("Proof of ownership (details only owner knows): ");

        claimService.submitClaim(itemId, name, contact, proof);
    }

    private static void adminMenu() {

        System.out.print("\nAdmin password: ");

        if (!readLine().equals(ADMIN_PASSWORD)) {
            System.out.println("Access denied.");
            return;
        }

        boolean inAdmin = true;

        while (inAdmin) {

            System.out.println("\n------- ADMIN MENU -------");
            System.out.println("1. View Pending Claims");
            System.out.println("2. Approve a Claim");
            System.out.println("3. Reject a Claim");
            System.out.println("4. View Rejected Claims");
            System.out.println("5. View All Claims (History)");
            System.out.println("6. Search Claim by ID");
            System.out.println("7. Mark Approved Item as Returned");
            System.out.println("8. Dashboard");
            System.out.println("9. Close an Item");
            System.out.println("10. Back");

            switch (readChoice(10)) {

                case "1":
                    claimService.displayPendingClaims();
                    break;

                case "2":
                    reviewClaim(true);
                    break;

                case "3":
                    reviewClaim(false);
                    break;

                case "4":
                    claimService.displayRejectedClaims();
                    break;

                case "5":
                    claimService.displayAllClaims();
                    break;

                case "6":
                    claimService.searchClaimById(
                            readId("Claim ID (e.g. CL001): ", "CL\\d+"));
                    break;

                case "7":
                    itemService.markItemReturned(
                            readId("Item ID (e.g. FB001): ", "FB\\d+"));
                    break;

                case "8":
                    showDashboard();
                    break;

                case "9":
                    closeItem();
                    break;

                case "10":
                    inAdmin = false;
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Counts are computed from the live data on every call
    private static void showDashboard() {

        System.out.println("\n======= ADMIN DASHBOARD =======");
        System.out.println("Total items:      "
                + itemService.getAllItems().size());

        System.out.println("\n-- Items by status --");
        System.out.println("LOST:             "
                + itemService.countByStatus(ItemStatus.LOST));
        System.out.println("FOUND:            "
                + itemService.countByStatus(ItemStatus.FOUND));
        System.out.println("CLAIM_PENDING:    "
                + itemService.countByStatus(ItemStatus.CLAIM_PENDING));
        System.out.println("APPROVED:         "
                + itemService.countByStatus(ItemStatus.APPROVED));
        System.out.println("RETURNED:         "
                + itemService.countByStatus(ItemStatus.RETURNED));
        System.out.println("CLOSED:           "
                + itemService.countByStatus(ItemStatus.CLOSED));

        System.out.println("\n-- Claims by status --");
        System.out.println("PENDING:          "
                + claimService.countByStatus(ClaimStatus.PENDING));
        System.out.println("APPROVED:         "
                + claimService.countByStatus(ClaimStatus.APPROVED));
        System.out.println("REJECTED:         "
                + claimService.countByStatus(ClaimStatus.REJECTED));
    }

    private static void closeItem() {

        String itemId = readId("Item ID (e.g. FB001): ", "FB\\d+");

        Item item = itemService.searchItemById(itemId);
        String error = itemService.getCloseError(item);

        if (error != null) {
            System.out.println("\nError: " + error);
            return;
        }

        System.out.println("\nItem ID: " + item.getItemId());
        System.out.println("Name: " + item.getName());
        System.out.println("Status: " + item.getStatus());

        if (confirm("Close this item? (Y/N): ")) {
            itemService.closeItem(item.getItemId());
        } else {
            System.out.println("\nCancelled. Item not changed.");
        }
    }

    private static boolean confirm(String prompt) {

        while (true) {
            System.out.print(prompt);
            String answer = readLine();

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("Please enter Y or N.");
        }
    }

    private static void reviewClaim(boolean approve) {

        claimService.displayPendingClaims();

        if (claimService.getPendingClaims().isEmpty()) {
            return;
        }

        String claimId = readId("Claim ID (e.g. CL001): ", "CL\\d+");

        // readText rejects blank input, so a reason is always given
        String reason = approve ? "" : readText("Rejection reason: ");

        claimService.reviewClaim(claimId, approve, reason);
    }

    private static void searchItem() {

        String itemId = readId("\nEnter Item ID (e.g. FB001): ", "FB\\d+");

        Item item = itemService.searchItemById(itemId);

        if (item != null) {

            System.out.println("\nItem found!");

            item.displayDetails();

        } else {

            System.out.println("\nItem not found.");
        }
    }
}
