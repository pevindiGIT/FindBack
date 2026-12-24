package com.findback.dto;

import com.findback.entity.Item;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;

import java.time.Instant;
import java.time.LocalDate;

// An item as its own reporter sees it: includes the contact they entered.
public record OwnItemResponse(
        String code,
        ItemType type,
        String name,
        String category,
        String location,
        LocalDate eventDate,
        String description,
        String contact,
        ItemStatus status,
        Instant createdAt) {

    public static OwnItemResponse from(Item i) {
        return new OwnItemResponse(i.getPublicCode(), i.getType(), i.getName(),
                i.getCategory(), i.getLocation(), i.getEventDate(),
                i.getDescription(), i.getContact(), i.getStatus(),
                i.getCreatedAt());
    }
}
