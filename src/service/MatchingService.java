
package service;

import model.Item;
import model.ItemStatus;
import model.LostItem;
import model.FoundItem;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class MatchingService {

    private static final int MATCH_THRESHOLD = 40;

    private static class Match {

        Item lostItem;
        Item foundItem;
        int score;

        Match(Item lostItem, Item foundItem, int score) {

            this.lostItem = lostItem;
            this.foundItem = foundItem;
            this.score = score;
        }
    }

    public void findMatches(List<Item> items) {

        List<Match> matches = new ArrayList<>();

        for (Item lost : items) {

            if (!(lost instanceof LostItem)
                    || lost.getStatus() != ItemStatus.LOST) {
                continue;
            }

            for (Item found : items) {

                if (!(found instanceof FoundItem)
                        || found.getStatus() != ItemStatus.FOUND) {
                    continue;
                }

                int score = calculateScore(lost, found);

                if (score >= MATCH_THRESHOLD) {
                    matches.add(new Match(lost, found, score));
                }
            }
        }

        if (matches.isEmpty()) {

            System.out.println("\nNo potential matches found.");
            return;
        }

        matches.sort(
                Comparator.comparingInt(
                        (Match match) -> match.score
                ).reversed()
        );

        System.out.println("\n========== POTENTIAL MATCHES ==========");

        for (Match match : matches) {

            System.out.println("\nMatch Score: " + match.score + "%");

            System.out.println("\nLost Item:");
            System.out.println("ID: " + match.lostItem.getItemId());
            System.out.println("Name: " + match.lostItem.getName());

            System.out.println("\nFound Item:");
            System.out.println("ID: " + match.foundItem.getItemId());
            System.out.println("Name: " + match.foundItem.getName());

            System.out.println("----------------------------------");
        }
    }

    private int calculateScore(Item lost, Item found) {

        int score = 0;

        // Category: 30 points
        if (lost.getCategory().trim().equalsIgnoreCase(
                found.getCategory().trim())) {

            score += 30;
        }

        // Location: 25 points
        if (lost.getLocation().trim().equalsIgnoreCase(
                found.getLocation().trim())) {

            score += 25;
        }

        // Date: 20 points
        long days = Math.abs(
                ChronoUnit.DAYS.between(
                        lost.getDate(),
                        found.getDate()
                )
        );

        if (days == 0) {
            score += 20;
        } else if (days <= 3) {
            score += 15;
        } else if (days <= 7) {
            score += 10;
        } else if (days <= 14) {
            score += 5;
        }

        // Item name: 25 points
        score += calculateNameScore(
                lost.getName(),
                found.getName()
        );

        return score;
    }

    private int calculateNameScore(String firstName, String secondName) {

        String first = firstName.toLowerCase().trim();
        String second = secondName.toLowerCase().trim();

        if (first.equals(second)) {
            return 25;
        }

        Set<String> firstWords = new HashSet<>(
                List.of(first.split("\\s+"))
        );

        Set<String> secondWords = new HashSet<>(
                List.of(second.split("\\s+"))
        );

        Set<String> commonWords = new HashSet<>(firstWords);
        commonWords.retainAll(secondWords);

        Set<String> allWords = new HashSet<>(firstWords);
        allWords.addAll(secondWords);

        if (allWords.isEmpty()) {
            return 0;
        }

        return (int) Math.round(
                (double) commonWords.size()
                        / allWords.size() * 25
        );
    }
}
