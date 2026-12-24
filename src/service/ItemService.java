
package service;

import model.Item;
import model.ItemStatus;
import model.LostItem;
import model.FoundItem;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class ItemService {

    private final List<Item> items = new ArrayList<>();

    private final FileStorageService storageService =
            new FileStorageService();

    private int nextItemNumber = 1;

    public ItemService() {
        loadItems();
    }

    private String generateItemId() {
        return String.format("FB%03d", nextItemNumber++);
    }

    private void loadItems() {

        try {
            items.addAll(storageService.loadItems());

            for (Item item : items) {

                String id = item.getItemId();

                if (id.matches("FB\\d+")) {
                    int number = Integer.parseInt(id.substring(2));
                    nextItemNumber = Math.max(
                            nextItemNumber, number + 1
                    );
                }
            }

            System.out.println(
                    items.size() + " saved item(s) loaded."
            );

        } catch (IOException e) {
            System.out.println(
                    "Could not load saved items: " + e.getMessage()
            );
        }
    }

    private void saveItems() {

        try {
            storageService.saveItems(items);
        } catch (IOException e) {
            System.out.println(
                    "Error saving items: " + e.getMessage()
            );
        }
    }

    public void registerLostItem(String name, String category,
                                 String location, LocalDate date,
                                 String description, String contactInfo) {

        String itemId = generateItemId();

        LostItem lostItem = new LostItem(
                itemId, name, category, location,
                date, description, contactInfo
        );

        items.add(lostItem);
        saveItems();

        System.out.println("\nLost item registered successfully!");
        System.out.println("Generated Item ID: " + itemId);
    }

    public void registerFoundItem(String name, String category,
                                  String location, LocalDate date,
                                  String description, String finderContact) {

        String itemId = generateItemId();

        FoundItem foundItem = new FoundItem(
                itemId, name, category, location,
                date, description, finderContact
        );

        items.add(foundItem);
        saveItems();

        System.out.println("\nFound item registered successfully!");
        System.out.println("Generated Item ID: " + itemId);
    }

    public void displayAllItems() {

        if (items.isEmpty()) {
            System.out.println("\nNo items registered yet.");
            return;
        }

        System.out.println("\n===== ALL REGISTERED ITEMS =====");

        for (Item item : items) {
            item.displayDetails();
            System.out.println("----------------------------");
        }
    }

    public Item searchItemById(String itemId) {

        for (Item item : items) {

            if (item.getItemId().equalsIgnoreCase(itemId)) {
                return item;
            }
        }

        return null;
    }

    public void updateItemStatus(Item item, ItemStatus status) {
        item.setStatus(status);
        saveItems();
    }

    public void markItemReturned(String itemId) {

        Item item = searchItemById(itemId);

        if (item == null) {
            System.out.println("\nError: item not found.");
            return;
        }

        if (item.getStatus() != ItemStatus.APPROVED) {
            System.out.println("\nError: only APPROVED items can be "
                    + "returned (current status: "
                    + item.getStatus() + ").");
            return;
        }

        updateItemStatus(item, ItemStatus.RETURNED);

        System.out.println("\nItem " + item.getItemId()
                + " marked as RETURNED.");
    }

    // Only LOST or FOUND items can be closed. Items with a pending or
    // approved claim (CLAIM_PENDING / APPROVED), RETURNED and CLOSED
    // items are rejected by the same status check.
    // Returns an error message, or null when the item can be closed.
    public String getCloseError(Item item) {

        if (item == null) {
            return "item not found.";
        }

        ItemStatus status = item.getStatus();

        if (status != ItemStatus.LOST && status != ItemStatus.FOUND) {
            return "cannot close an item with status " + status
                    + ". Only LOST or FOUND items can be closed.";
        }

        return null;
    }

    public void closeItem(String itemId) {

        Item item = searchItemById(itemId);
        String error = getCloseError(item);

        if (error != null) {
            System.out.println("\nError: " + error);
            return;
        }

        updateItemStatus(item, ItemStatus.CLOSED);

        System.out.println("\nItem " + item.getItemId()
                + " has been CLOSED.");
    }

    public int countByStatus(ItemStatus status) {

        int count = 0;

        for (Item item : items) {
            if (item.getStatus() == status) {
                count++;
            }
        }

        return count;
    }

    public List<Item> getAllItems() {
        return new ArrayList<>(items);
    }
}
