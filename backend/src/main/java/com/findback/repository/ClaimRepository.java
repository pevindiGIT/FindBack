package com.findback.repository;

import com.findback.entity.Claim;
import com.findback.entity.ClaimStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    @EntityGraph(attributePaths = "item")
    Optional<Claim> findByPublicCode(String publicCode);

    @EntityGraph(attributePaths = "item")
    Optional<Claim> findByPublicCodeAndClaimantId(String publicCode, Long claimantId);

    @EntityGraph(attributePaths = "item")
    List<Claim> findByClaimantIdOrderByIdDesc(Long claimantId);

    @EntityGraph(attributePaths = "item")
    List<Claim> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "item")
    List<Claim> findByStatusOrderByIdDesc(ClaimStatus status);

    @Query(value = "select nextval('claim_code_seq')", nativeQuery = true)
    long nextCodeNumber();
}
