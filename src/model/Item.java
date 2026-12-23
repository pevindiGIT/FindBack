
package model;

import java.time.LocalDate;

public abstract class Item {

    private String itemId;
    private String name;
    private String category;
    private String location;
    private LocalDate date;
    private ItemStatus status;

    public Item(String itemId, String name, String category,
                String location, LocalDate date, ItemStatus status) {

        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.location = location;
        this.date = date;
        this.status = status;
    }

    // Getters

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getDate() {
        return date;
    }

    public ItemStatus getStatus() {
        return status;
    }

    // Setter

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    // Display item details

    public void displayDetails() {

        System.out.println("Item ID: " + itemId);
        System.out.println("Name: " + name);
        System.out.println("Category: " + category);
        System.out.println("Location: " + location);
        System.out.println("Date: " + date);
        System.out.println("Status: " + status);
    }
}
