
package model;

import java.time.LocalDate;

public class FoundItem extends Item {

    private String description;
    private String finderContact;

    public FoundItem(String itemId, String name, String category,
                     String location, LocalDate date,
                     String description, String finderContact) {

        super(itemId, name, category, location, date, ItemStatus.FOUND);

        this.description = description;
        this.finderContact = finderContact;
    }

    public String getDescription() {
        return description;
    }

    public String getFinderContact() {
        return finderContact;
    }

    @Override
    public void displayDetails() {

        System.out.println("\n--- FOUND ITEM ---");

        super.displayDetails();

        System.out.println("Description: " + description);
        System.out.println("Finder Contact: " + finderContact);
    }
}
