
package service;

import model.Claim;
import model.ClaimStatus;
import model.Item;
import model.ItemStatus;
import model.LostItem;
import model.FoundItem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class FileStorageService {

    private final Path filePath = Path.of("data", "items.txt");
    private final Path claimsPath = Path.of("data", "claims.txt");

    public void saveItems(List<Item> items) throws IOException {

        Files.createDirectories(filePath.getParent());

        List<String> lines = new ArrayList<>();

        for (Item item : items) {

            String type = item instanceof LostItem ? "LOST" : "FOUND";

            String description;
            String contact;

            if (item instanceof LostItem) {
                LostItem lost = (LostItem) item;
                description = lost.getDescription();
                contact = lost.getContactInfo();
            } else {
                FoundItem found = (FoundItem) item;
                description = found.getDescription();
                contact = found.getFinderContact();
            }

            String line = String.join("|",
                    type,
                    encode(item.getItemId()),
                    encode(item.getName()),
                    encode(item.getCategory()),
                    encode(item.getLocation()),
                    item.getDate().toString(),
                    encode(description),
                    encode(contact),
                    item.getStatus().name()
            );

            lines.add(line);
        }

        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    public List<Item> loadItems() throws IOException {

        List<Item> items = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return items;
        }

        List<String> lines = Files.readAllLines(
                filePath, StandardCharsets.UTF_8
        );

        for (String line : lines) {

            try {
                String[] data = line.split("\\|", -1);

                if (data.length != 9) {
                    continue;
                }

                String type = data[0];
                String itemId = decode(data[1]);
                String name = decode(data[2]);
                String category = decode(data[3]);
                String location = decode(data[4]);
                LocalDate date = LocalDate.parse(data[5]);
                String description = decode(data[6]);
                String contact = decode(data[7]);
                ItemStatus status = ItemStatus.valueOf(data[8]);

                Item item;

                if (type.equals("LOST")) {
                    item = new LostItem(
                            itemId, name, category, location,
                            date, description, contact
                    );
                } else if (type.equals("FOUND")) {
                    item = new FoundItem(
                            itemId, name, category, location,
                            date, description, contact
                    );
                } else {
                    continue;
                }

                item.setStatus(status);
                items.add(item);

            } catch (Exception e) {
                System.out.println(
                        "Warning: Could not load an invalid item record."
                );
            }
        }

        return items;
    }

    public void saveClaims(List<Claim> claims) throws IOException {

        Files.createDirectories(claimsPath.getParent());

        List<String> lines = new ArrayList<>();

        for (Claim c : claims) {
            lines.add(String.join("|",
                    encode(c.getClaimId()),
                    encode(c.getItemId()),
                    encode(c.getClaimantName()),
                    encode(c.getClaimantContact()),
                    encode(c.getProofDescription()),
                    c.getClaimDate().toString(),
                    c.getStatus().name(),
                    encode(c.getRejectionReason())
            ));
        }

        Files.write(claimsPath, lines, StandardCharsets.UTF_8);
    }

    public List<Claim> loadClaims() throws IOException {

        List<Claim> claims = new ArrayList<>();

        if (!Files.exists(claimsPath)) {
            return claims;
        }

        for (String line : Files.readAllLines(
                claimsPath, StandardCharsets.UTF_8)) {

            try {
                String[] d = line.split("\\|", -1);

                // 7 fields = older file without a rejection reason
                if (d.length != 7 && d.length != 8) {
                    continue;
                }

                claims.add(new Claim(
                        decode(d[0]), decode(d[1]), decode(d[2]),
                        decode(d[3]), decode(d[4]),
                        LocalDate.parse(d[5]),
                        ClaimStatus.valueOf(d[6]),
                        d.length == 8 ? decode(d[7]) : ""
                ));

            } catch (Exception e) {
                System.out.println(
                        "Warning: Could not load an invalid claim record."
                );
            }
        }

        return claims;
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8
        );
    }
}
