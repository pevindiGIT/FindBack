
package model;

import java.time.LocalDate;

public class LostItem extends Item {

    private String description;
    private String contactInfo;

    public LostItem(String itemId, String name, String category,
                    String location, LocalDate date,
                    String description, String contactInfo) {

        super(itemId, name, category, location, date, ItemStatus.LOST);

        this.description = description;
        this.contactInfo = contactInfo;
    }

    public String getDescription() {
        return description;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    @Override
    public void displayDetails() {

        System.out.println("\n--- LOST ITEM ---");

        super.displayDetails();

        System.out.println("Description: " + description);
        System.out.println("Contact: " + contactInfo);
    }
}
