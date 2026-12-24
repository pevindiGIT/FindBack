package com.findback.service;

import com.findback.dto.ItemResponse;
import com.findback.dto.MatchResponse;
import com.findback.entity.Item;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;
import com.findback.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MatchingService {

    private final ItemRepository itemRepository;
    private final ItemService itemService;
    private final MatchScorer scorer = new MatchScorer();

    public MatchingService(ItemRepository itemRepository,
                           ItemService itemService) {
        this.itemRepository = itemRepository;
        this.itemService = itemService;
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> findAllMatches() {
        return toResponses(scorer.findMatches(openItems()));
    }

    // Matches for one item. An item that is not open has no matches.
    @Transactional(readOnly = true)
    public List<MatchResponse> findMatchesFor(String code) {

        Item item = itemService.findEntity(code);

        return toResponses(scorer.findMatches(openItems()).stream()
                .filter(m -> m.lostItem().getId().equals(item.getId())
                        || m.foundItem().getId().equals(item.getId()))
                .toList());
    }

    private List<Item> openItems() {

        List<Item> items = new ArrayList<>(
                itemRepository.findByTypeAndStatus(ItemType.LOST, ItemStatus.LOST));

        items.addAll(
                itemRepository.findByTypeAndStatus(ItemType.FOUND, ItemStatus.FOUND));

        return items;
    }

    private List<MatchResponse> toResponses(List<MatchScorer.Match> matches) {
        return matches.stream().map(m -> new MatchResponse(m.score(),
                ItemResponse.from(m.lostItem()),
                ItemResponse.from(m.foundItem()))).toList();
    }
}
