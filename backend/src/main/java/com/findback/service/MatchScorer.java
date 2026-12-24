package com.findback.service;

import com.findback.entity.Item;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Pure port of the V1 MatchingService scoring. No database access.
public class MatchScorer {

    public static final int MATCH_THRESHOLD = 40;

    public record Match(Item lostItem, Item foundItem, int score) {
    }

    // Only open items take part: LOST lost items and FOUND found items.
    public List<Match> findMatches(List<Item> items) {

        List<Match> matches = new ArrayList<>();

        for (Item lost : items) {

            if (lost.getType() != ItemType.LOST
                    || lost.getStatus() != ItemStatus.LOST) {
                continue;
            }

            for (Item found : items) {

                if (found.getType() != ItemType.FOUND
                        || found.getStatus() != ItemStatus.FOUND) {
                    continue;
                }

                int score = calculateScore(lost, found);

                if (score >= MATCH_THRESHOLD) {
                    matches.add(new Match(lost, found, score));
                }
            }
        }

        matches.sort(Comparator.comparingInt(Match::score).reversed());

        return matches;
    }

    public int calculateScore(Item lost, Item found) {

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
        long days = Math.abs(ChronoUnit.DAYS.between(
                lost.getEventDate(), found.getEventDate()));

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
        score += calculateNameScore(lost.getName(), found.getName());

        return score;
    }

    int calculateNameScore(String firstName, String secondName) {

        String first = firstName.toLowerCase().trim();
        String second = secondName.toLowerCase().trim();

        if (first.equals(second)) {
            return 25;
        }

        Set<String> firstWords = new HashSet<>(List.of(first.split("\\s+")));
        Set<String> secondWords = new HashSet<>(List.of(second.split("\\s+")));

        Set<String> commonWords = new HashSet<>(firstWords);
        commonWords.retainAll(secondWords);

        Set<String> allWords = new HashSet<>(firstWords);
        allWords.addAll(secondWords);

        if (allWords.isEmpty()) {
            return 0;
        }

        return (int) Math.round(
                (double) commonWords.size() / allWords.size() * 25);
    }
}
