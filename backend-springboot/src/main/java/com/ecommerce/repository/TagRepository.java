package com.ecommerce.repository;

import com.ecommerce.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TagRepository extends JpaRepository<Tag, UUID> {
    Optional<Tag> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<Tag> findByIsActiveTrueAndIsDeletedFalse();
    List<Tag> findByIdIn(List<UUID> ids);
    List<Tag> findByNameContainingIgnoreCase(String keyword);
}
