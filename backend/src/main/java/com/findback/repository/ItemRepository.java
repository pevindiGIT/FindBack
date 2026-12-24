package com.findback.repository;

import com.findback.entity.Item;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ItemRepository
        extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    Optional<Item> findByPublicCode(String publicCode);

    List<Item> findByReportedByOrderByIdDesc(Long reportedBy);

    List<Item> findByTypeAndStatus(ItemType type, ItemStatus status);

    @Query(value = "select nextval('item_code_seq')", nativeQuery = true)
    long nextCodeNumber();
}
