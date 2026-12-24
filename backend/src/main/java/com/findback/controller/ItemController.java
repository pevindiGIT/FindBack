package com.findback.controller;

import com.findback.dto.CreateItemRequest;
import com.findback.dto.ItemResponse;
import com.findback.dto.MatchResponse;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;
import com.findback.security.AuthUser;
import com.findback.service.ItemService;
import com.findback.service.MatchingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;
    private final MatchingService matchingService;

    public ItemController(ItemService itemService,
                          MatchingService matchingService) {
        this.itemService = itemService;
        this.matchingService = matchingService;
    }

    @PostMapping
    public ResponseEntity<ItemResponse> create(
            @AuthenticationPrincipal AuthUser user,
            @Valid @RequestBody CreateItemRequest request) {

        ItemResponse created = itemService.create(request, user.id());

        return ResponseEntity.created(
                URI.create("/api/items/" + created.code())).body(created);
    }

    @GetMapping
    public List<ItemResponse> search(
            @RequestParam(required = false) ItemType type,
            @RequestParam(required = false) ItemStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q) {

        return itemService.search(type, status, category, q);
    }

    @GetMapping("/{code}")
    public ItemResponse get(@PathVariable String code) {
        return itemService.getByCode(code);
    }

    @GetMapping("/{code}/matches")
    public List<MatchResponse> matches(@PathVariable String code) {
        return matchingService.findMatchesFor(code);
    }
}
