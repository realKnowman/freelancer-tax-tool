package com.ftt.repo;

import com.ftt.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    List<Category> findByAccountId(UUID accountId);

    List<Category> findByAccount_IdAndType(UUID accountId, String type);

    List<Category> findByAccount_IdAndIsActiveTrue(UUID accountId);
}