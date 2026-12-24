package com.findback.dto;

public record MatchResponse(int score, ItemResponse lostItem,
                            ItemResponse foundItem) {
}
