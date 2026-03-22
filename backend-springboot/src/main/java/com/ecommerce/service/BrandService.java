package com.ecommerce.service;

import com.ecommerce.entity.Brand;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.BrandRepository;
import com.ecommerce.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;

    @Transactional
    public Brand createBrand(String name, String description, String logoUrl, String website) {
        if (brandRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Brand", "name", name);
        }
        Brand brand = Brand.builder()
            .name(name.trim())
            .slug(SlugUtil.toSlug(name))
            .description(description)
            .logoUrl(logoUrl)
            .websiteUrl(website)
            .isActive(true)
            .build();
        return brandRepository.save(brand);
    }

    @Transactional
    public Brand updateBrand(UUID id, String name, String description, String logoUrl, String website) {
        Brand brand = brandRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Brand", "id", id));
        if (name != null) { brand.setName(name); brand.setSlug(SlugUtil.toSlug(name)); }
        if (description != null) brand.setDescription(description);
        if (logoUrl != null) brand.setLogoUrl(logoUrl);
        if (website != null) brand.setWebsiteUrl(website);
        return brandRepository.save(brand);
    }

    @Transactional(readOnly = true)
    public Brand getBrandById(UUID id) {
        return brandRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Brand", "id", id));
    }

    @Transactional(readOnly = true)
    public List<Brand> getAllBrands() {
        return brandRepository.findByIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public Page<Brand> searchBrands(String keyword, Pageable pageable) {
        return brandRepository.searchByName(keyword, pageable);
    }

    @Transactional
    public void deleteBrand(UUID id) {
        brandRepository.deleteById(id);
    }
}
