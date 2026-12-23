
package service;

import model.Item;
import model.LostItem;
import model.FoundItem;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class ItemService {

    private List<Item> items = new ArrayList<>();

    private int nextItemNumber = 1;

    // Generate unique item ID

    private String generateItemId() {
        return String.format("FB%03d", nextItemNumber++);
    }

    // Register a lost item

    public void registerLostItem(String name, String category,
                                 String location, LocalDate date,
                                 String description, String contactInfo) {

        String itemId = generateItemId();

        LostItem lostItem = new LostItem(
                itemId, name, category, location,
                date, description, contactInfo
        );

        items.add(lostItem);

        System.out.println("Lost item registered successfully!");
        System.out.println("Generated Item ID: " + itemId);
    }

    // Register a found item

    public void registerFoundItem(String name, String category,
                                  String location, LocalDate date,
                                  String description, String finderContact) {

        String itemId = generateItemId();

        FoundItem foundItem = new FoundItem(
                itemId, name, category, location,
                date, description, finderContact
        );

        items.add(foundItem);

        System.out.println("Found item registered successfully!");
        System.out.println("Generated Item ID: " + itemId);
    }

    // Display all items

    public void displayAllItems() {

        if (items.isEmpty()) {
            System.out.println("No items registered yet.");
            return;
        }

        System.out.println("\n===== ALL REGISTERED ITEMS =====");

        for (Item item : items) {
            item.displayDetails();
            System.out.println("----------------------------");
        }
    }

    // Search item by ID

    public Item searchItemById(String itemId) {

        for (Item item : items) {

            if (item.getItemId().equalsIgnoreCase(itemId)) {
                return item;
            }
        }

        return null;
    }
}
