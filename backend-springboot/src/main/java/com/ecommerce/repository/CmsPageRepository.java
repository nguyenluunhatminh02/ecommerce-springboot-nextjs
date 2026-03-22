package com.ecommerce.repository;

import com.ecommerce.entity.CmsPage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CmsPageRepository extends JpaRepository<CmsPage, Long> {

    Optional<CmsPage> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<CmsPage> findByStatusAndShowInNavigationTrue(CmsPage.PageStatus status);

    List<CmsPage> findByStatusAndShowInFooterTrue(CmsPage.PageStatus status);

    Page<CmsPage> findByStatus(CmsPage.PageStatus status, Pageable pageable);

    Page<CmsPage> findByPageType(CmsPage.PageType pageType, Pageable pageable);

    List<CmsPage> findByParentIdAndStatus(Long parentId, CmsPage.PageStatus status);
}
