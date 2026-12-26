package com.findback.service;

import com.findback.dto.CreateItemRequest;
import com.findback.dto.ItemResponse;
import com.findback.dto.OwnItemResponse;
import com.findback.entity.Item;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;
import com.findback.exception.ConflictException;
import com.findback.exception.NotFoundException;
import com.findback.repository.ItemRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ItemResponse create(CreateItemRequest req, Long reporterId) {

        String code = String.format("FB%03d", itemRepository.nextCodeNumber());

        Item item = new Item(code, req.type(), req.name().trim(),
                req.category().trim(), req.location().trim(),
                req.eventDate(), req.description().trim(),
                req.contact().trim(), reporterId);

        return ItemResponse.from(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> search(ItemType type, ItemStatus status,
                                     String category, String q) {

        Specification<Item> spec = (root, query, cb) -> cb.conjunction();

        if (type != null) {
            spec = spec.and((r, cq, cb) -> cb.equal(r.get("type"), type));
        }

        if (status != null) {
            spec = spec.and((r, cq, cb) -> cb.equal(r.get("status"), status));
        }

        if (category != null && !category.isBlank()) {
            String wanted = category.trim().toLowerCase();
            spec = spec.and((r, cq, cb) ->
                    cb.equal(cb.lower(r.get("category")), wanted));
        }

        if (q != null && !q.isBlank()) {
            // escape LIKE wildcards so "%" and "_" are searched as text
            String pattern = "%" + q.trim().toLowerCase()
                    .replace("\\", "\\\\").replace("%", "\\%")
                    .replace("_", "\\_") + "%";
            spec = spec.and((r, cq, cb) -> cb.or(
                    cb.like(cb.lower(r.get("name")), pattern, '\\'),
                    cb.like(cb.lower(r.get("category")), pattern, '\\'),
                    cb.like(cb.lower(r.get("location")), pattern, '\\'),
                    cb.like(cb.lower(r.get("description")), pattern, '\\')));
        }

        Sort newestFirst = Sort.by(Sort.Direction.DESC, "createdAt", "id");

        return itemRepository.findAll(spec, newestFirst).stream()
                .map(ItemResponse::from).toList();
    }

    // A user's own items, including the contact they entered.
    @Transactional(readOnly = true)
    public List<OwnItemResponse> listOwn(Long userId) {
        return itemRepository.findByReportedByOrderByIdDesc(userId).stream()
                .map(OwnItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse getByCode(String code) {
        return ItemResponse.from(findEntity(code));
    }

    // Admin: APPROVED -> RETURNED (V1 rule).
    @Transactional
    public ItemResponse markReturned(String code) {
        Item item = findEntity(code);
        if (item.getStatus() != ItemStatus.APPROVED) {
            throw new ConflictException("Only APPROVED items can be marked returned (status: "
                    + item.getStatus() + ").");
        }
        item.setStatus(ItemStatus.RETURNED);
        return ItemResponse.from(item);
    }

    // Admin: LOST or FOUND -> CLOSED (V1 rule). Items with a pending or
    // approved claim, or already closed/returned, are refused.
    @Transactional
    public ItemResponse close(String code) {
        Item item = findEntity(code);
        if (item.getStatus() != ItemStatus.LOST && item.getStatus() != ItemStatus.FOUND) {
            throw new ConflictException("Only LOST or FOUND items can be closed (status: "
                    + item.getStatus() + ").");
        }
        item.setStatus(ItemStatus.CLOSED);
        return ItemResponse.from(item);
    }

    // Shared by the other services.
    Item findEntity(String code) {
        return itemRepository.findByPublicCode(Codes.item(code))
                .orElseThrow(() -> new NotFoundException("Item not found."));
    }
}
