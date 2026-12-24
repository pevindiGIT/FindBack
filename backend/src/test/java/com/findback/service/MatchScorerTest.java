package com.findback.service;

import com.findback.entity.Item;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Checks that the scoring is identical to the V1 console MatchingService.
class MatchScorerTest {

    private final MatchScorer scorer = new MatchScorer();

    private static final LocalDate DAY = LocalDate.of(2026, 3, 10);

    private static Item lost(String name, String category, String location,
                             LocalDate date) {
        return new Item("FB001", ItemType.LOST, name, category, location,
                date, "d", "c");
    }

    private static Item found(String name, String category, String location,
                              LocalDate date) {
        return new Item("FB002", ItemType.FOUND, name, category, location,
                date, "d", "c");
    }

    @Test
    void identicalItemsScore100() {
        assertEquals(100, scorer.calculateScore(
                lost("Black Phone", "Electronics", "Library", DAY),
                found("Black Phone", "Electronics", "Library", DAY)));
    }

    @Test
    void categoryAndLocationIgnoreCaseAndWhitespace() {
        // 30 + 25 + 20 (same day) + 0 (different names)
        assertEquals(75, scorer.calculateScore(
                lost("Wallet", "Electronics", "Library", DAY),
                found("Phone", "  electronics ", "LIBRARY", DAY)));
    }

    @Test
    void dateBuckets() {
        Item l = lost("a", "x", "y", DAY);
        // category + location + name already 80; add date points
        assertEquals(100, scorer.calculateScore(l, found("a", "x", "y", DAY)));
        assertEquals(95, scorer.calculateScore(l, found("a", "x", "y", DAY.plusDays(3))));
        assertEquals(90, scorer.calculateScore(l, found("a", "x", "y", DAY.minusDays(7))));
        assertEquals(85, scorer.calculateScore(l, found("a", "x", "y", DAY.plusDays(14))));
        assertEquals(80, scorer.calculateScore(l, found("a", "x", "y", DAY.plusDays(15))));
    }

    @Test
    void nameScoreUsesWordOverlapAndV1Rounding() {
        assertEquals(25, scorer.calculateNameScore("Black Phone", " black phone "));
        // 1 common of 2 words = 12.5 -> Math.round -> 13
        assertEquals(13, scorer.calculateNameScore("black phone", "phone"));
        // 1 common of 4 distinct words = 6.25 -> 6
        assertEquals(6, scorer.calculateNameScore("red water bottle", "bottle cap"));
        assertEquals(0, scorer.calculateNameScore("keys", "wallet"));
    }

    @Test
    void onlyScoresAtOrAboveThresholdAreReturnedBestFirst() {
        Item l = lost("Black Phone", "Electronics", "Library", DAY);
        Item strong = found("Black Phone", "Electronics", "Library", DAY);
        // category 30 + 5 (14 days) = 35 -> below 40, dropped
        Item weak = found("Umbrella", "Electronics", "Gym", DAY.plusDays(14));
        // category 30 + location 25 = 55
        Item medium = found("Umbrella", "Electronics", "Library", DAY.plusDays(30));

        List<MatchScorer.Match> matches =
                scorer.findMatches(List.of(l, weak, medium, strong));

        assertEquals(2, matches.size());
        assertEquals(100, matches.get(0).score());
        assertEquals(55, matches.get(1).score());
        assertTrue(matches.stream().allMatch(m -> m.score() >= MatchScorer.MATCH_THRESHOLD));
    }

    @Test
    void itemsThatAreNotOpenAreSkipped() {
        Item l = lost("Phone", "Electronics", "Library", DAY);
        Item pending = found("Phone", "Electronics", "Library", DAY);
        pending.setStatus(ItemStatus.CLAIM_PENDING);
        Item closed = found("Phone", "Electronics", "Library", DAY);
        closed.setStatus(ItemStatus.CLOSED);
        Item returned = found("Phone", "Electronics", "Library", DAY);
        returned.setStatus(ItemStatus.RETURNED);

        assertTrue(scorer.findMatches(List.of(l, pending, closed, returned)).isEmpty());
    }

    @Test
    void lostItemsAreNeverMatchedWithEachOther() {
        assertTrue(scorer.findMatches(List.of(
                lost("Phone", "Electronics", "Library", DAY),
                lost("Phone", "Electronics", "Library", DAY))).isEmpty());
    }
}
