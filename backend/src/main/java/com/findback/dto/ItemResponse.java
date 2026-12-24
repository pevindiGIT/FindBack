package com.findback.dto;

import com.findback.entity.Item;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;

import java.time.Instant;
import java.time.LocalDate;

// Public view of an item: the private contact field is deliberately absent.
public record ItemResponse(
        String code,
        ItemType type,
        String name,
        String category,
        String location,
        LocalDate eventDate,
        String description,
        ItemStatus status,
        Instant createdAt) {

    public static ItemResponse from(Item i) {
        return new ItemResponse(i.getPublicCode(), i.getType(), i.getName(),
                i.getCategory(), i.getLocation(), i.getEventDate(),
                i.getDescription(), i.getStatus(), i.getCreatedAt());
    }
}
