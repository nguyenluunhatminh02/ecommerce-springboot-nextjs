package com.ecommerce.repository;

import com.ecommerce.entity.MediaFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;

@Repository
public interface MediaFileRepository extends JpaRepository<MediaFile, Long>, JpaSpecificationExecutor<MediaFile> {

    Page<MediaFile> findByShopId(UUID shopId, Pageable pageable);

    Page<MediaFile> findByMediaType(MediaFile.MediaType mediaType, Pageable pageable);

    Page<MediaFile> findByFolder(String folder, Pageable pageable);

    Page<MediaFile> findByUploadedById(UUID userId, Pageable pageable);

    @Query("SELECT mf FROM MediaFile mf WHERE LOWER(mf.originalFileName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(mf.tags) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<MediaFile> search(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT DISTINCT mf.folder FROM MediaFile mf WHERE mf.shop.id = :shopId AND mf.folder IS NOT NULL")
    List<String> findDistinctFolders(@Param("shopId") UUID shopId);

    @Query("SELECT SUM(mf.fileSize) FROM MediaFile mf WHERE mf.shop.id = :shopId")
    Long getTotalStorageUsed(@Param("shopId") UUID shopId);
}