package com.findback.controller;

import com.findback.dto.ItemResponse;
import com.findback.service.ItemService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// ADMIN only: /api/admin/** is locked in SecurityConfig.
@RestController
@RequestMapping("/api/admin/items")
public class AdminItemController {

    private final ItemService itemService;

    public AdminItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping("/{code}/return")
    public ItemResponse markReturned(@PathVariable String code) {
        return itemService.markReturned(code);
    }

    @PostMapping("/{code}/close")
    public ItemResponse close(@PathVariable String code) {
        return itemService.close(code);
    }
}
