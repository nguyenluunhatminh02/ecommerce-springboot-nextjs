package com.ecommerce.service.impl;

import com.ecommerce.dto.request.CreateProductRequest;
import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.entity.*;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.repository.*;
import com.ecommerce.service.ProductService;
import com.ecommerce.util.SlugUtil;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ShopRepository shopRepository;
    private final TagRepository tagRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse createProduct(UUID shopUserId, CreateProductRequest request) {
        Shop shop = shopRepository.findByUserId(shopUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "userId", shopUserId));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Brand brand = null;
        if (request.getBrandId() != null) {
            brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new ResourceNotFoundException("Brand", "id", request.getBrandId()));
        }

        String slug = generateUniqueSlug(request.getName());
        String sku = generateUniqueSku(request.getName());

        Product product = Product.builder()
                .name(request.getName())
                .slug(slug)
                .sku(sku)
                .shortDescription(request.getShortDescription())
                .description(request.getDescription())
                .price(request.getPrice())
                .compareAtPrice(request.getCompareAtPrice())
                .costPrice(request.getCostPrice())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .quantity(request.getQuantity())
                .lowStockThreshold(request.getLowStockThreshold() != null ? request.getLowStockThreshold() : 10)
                .weight(request.getWeight())
                .weightUnit(request.getWeightUnit())
                .length(request.getLength())
                .width(request.getWidth())
                .height(request.getHeight())
                .dimensionUnit(request.getDimensionUnit())
                .status(ProductStatus.DRAFT)
                .isFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false)
                .isDigital(request.getIsDigital() != null ? request.getIsDigital() : false)
                .requiresShipping(request.getRequiresShipping() != null ? request.getRequiresShipping() : true)
                .isTaxable(request.getIsTaxable() != null ? request.getIsTaxable() : true)
                .taxRate(request.getTaxRate())
                .metaTitle(request.getMetaTitle())
                .metaDescription(request.getMetaDescription())
                .metaKeywords(request.getMetaKeywords())
                .category(category)
                .shop(shop)
                .brand(brand)
                .build();

        // Add images
        if (request.getImages() != null) {
            for (var imgReq : request.getImages()) {
                ProductImage image = new ProductImage();
                image.setUrl(imgReq.getUrl());
                image.setAltText(imgReq.getAltText());
                image.setSortOrder(imgReq.getSortOrder());
                image.setIsPrimary(imgReq.getIsPrimary());
                product.addImage(image);
            }
        }

        // Add variants
        if (request.getVariants() != null) {
            for (var varReq : request.getVariants()) {
                ProductVariant variant = new ProductVariant();
                variant.setName(varReq.getName());
                variant.setSku(varReq.getSku() != null ? varReq.getSku() : sku + "-V" + UUID.randomUUID().toString().substring(0, 6));
                variant.setPrice(varReq.getPrice());
                variant.setCompareAtPrice(varReq.getCompareAtPrice());
                variant.setQuantity(varReq.getQuantity() != null ? varReq.getQuantity() : 0);
                variant.setImageUrl(varReq.getImageUrl());
                variant.setIsActive(true);
                product.addVariant(variant);
            }
        }

        // Add tags
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            List<Tag> tags = tagRepository.findByIdIn(request.getTagIds());
            product.setTags(new HashSet<>(tags));
        }

        Product saved = productRepository.save(product);
        log.info("Product created: {} ({})", saved.getName(), saved.getId());
        return productMapper.toResponse(saved);
    }

    @Override
    public ProductResponse updateProduct(UUID productId, UUID shopUserId, CreateProductRequest request) {
        Product product = productRepository.findByIdAndIsDeletedFalse(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        Shop shop = shopRepository.findByUserId(shopUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "userId", shopUserId));

        if (!product.getShop().getId().equals(shop.getId())) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Brand brand = null;
        if (request.getBrandId() != null) {
            brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new ResourceNotFoundException("Brand", "id", request.getBrandId()));
        }

        product.setName(request.getName());
        if (!product.getName().equals(request.getName())) {
            product.setSlug(generateUniqueSlug(request.getName()));
        }
        product.setShortDescription(request.getShortDescription());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCompareAtPrice(request.getCompareAtPrice());
        product.setCostPrice(request.getCostPrice());
        if (request.getCurrency() != null) product.setCurrency(request.getCurrency());
        product.setQuantity(request.getQuantity());
        if (request.getLowStockThreshold() != null) product.setLowStockThreshold(request.getLowStockThreshold());
        product.setWeight(request.getWeight());
        product.setWeightUnit(request.getWeightUnit());
        product.setLength(request.getLength());
        product.setWidth(request.getWidth());
        product.setHeight(request.getHeight());
        if (request.getDimensionUnit() != null) product.setDimensionUnit(request.getDimensionUnit());
        if (request.getIsFeatured() != null) product.setIsFeatured(request.getIsFeatured());
        if (request.getIsDigital() != null) product.setIsDigital(request.getIsDigital());
        if (request.getRequiresShipping() != null) product.setRequiresShipping(request.getRequiresShipping());
        if (request.getIsTaxable() != null) product.setIsTaxable(request.getIsTaxable());
        product.setTaxRate(request.getTaxRate());
        product.setMetaTitle(request.getMetaTitle());
        product.setMetaDescription(request.getMetaDescription());
        product.setMetaKeywords(request.getMetaKeywords());
        product.setCategory(category);
        product.setBrand(brand);

        // Update tags
        if (request.getTagIds() != null) {
            List<Tag> tags = tagRepository.findByIdIn(request.getTagIds());
            product.setTags(new HashSet<>(tags));
        }

        Product saved = productRepository.save(product);
        log.info("Product updated: {} ({})", saved.getName(), saved.getId());
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductBySlug(String slug) {
        Product product = productRepository.findBySlugAndIsDeletedFalse(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "slug", slug));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID productId) {
        Product product = productRepository.findByIdAndIsDeletedFalse(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> filterProducts(ProductFilterRequest filter) {
        Specification<Product> spec = buildFilterSpecification(filter);

        Sort sort = buildSort(filter.getSortBy(), filter.getSortDirection());
        Pageable pageable = PageRequest.of(
                filter.getPage() != null ? filter.getPage() : 0,
                filter.getSize() != null ? filter.getSize() : 20,
                sort
        );

        Page<Product> page = productRepository.findAll(spec, pageable);
        return toPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getFeaturedProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findFeaturedProducts(pageable);
        return toPageResponse(products);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getBestSellers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findBestSellingProducts(pageable);
        return toPageResponse(products);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getNewArrivals(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findNewArrivals(pageable);
        return toPageResponse(products);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getDeals(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findDealsProducts(pageable);
        return toPageResponse(products);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getRelatedProducts(UUID productId, int size) {
        Pageable pageable = PageRequest.of(0, size);
        Page<Product> products = productRepository.findRelatedProducts(productId, pageable);
        return toPageResponse(products);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getShopProducts(UUID shopId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> products = productRepository.findByShopIdAndIsDeletedFalse(shopId, pageable);
        return toPageResponse(products);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> searchProducts(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.searchProducts(keyword, pageable);
        return toPageResponse(products);
    }

    @Override
    public void publishProduct(UUID productId, UUID shopUserId) {
        Product product = productRepository.findByIdAndIsDeletedFalse(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        Shop shop = shopRepository.findByUserId(shopUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "userId", shopUserId));

        if (!product.getShop().getId().equals(shop.getId())) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }

        product.setStatus(ProductStatus.ACTIVE);
        productRepository.save(product);
        log.info("Product published: {} ({})", product.getName(), product.getId());
    }

    @Override
    public void deleteProduct(UUID productId, UUID shopUserId) {
        Product product = productRepository.findByIdAndIsDeletedFalse(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        Shop shop = shopRepository.findByUserId(shopUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "userId", shopUserId));

        if (!product.getShop().getId().equals(shop.getId())) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }

        product.setIsDeleted(true);
        product.setStatus(ProductStatus.INACTIVE);
        productRepository.save(product);
        log.info("Product deleted (soft): {} ({})", product.getName(), product.getId());
    }

    @Override
    public void incrementViewCount(UUID productId) {
        productRepository.incrementViewCount(productId);
    }

    // ======================== PRIVATE HELPERS ========================

    private String generateUniqueSlug(String name) {
        String slug = SlugUtil.toSlug(name);
        String originalSlug = slug;
        int counter = 1;
        while (productRepository.existsBySlug(slug)) {
            slug = originalSlug + "-" + counter++;
        }
        return slug;
    }

    private String generateUniqueSku(String name) {
        String base = name.replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
        if (base.length() > 6) base = base.substring(0, 6);
        String sku = "SKU-" + base + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        while (productRepository.existsBySku(sku)) {
            sku = "SKU-" + base + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        return sku;
    }

    private Specification<Product> buildFilterSpecification(ProductFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Only non-deleted products
            predicates.add(cb.equal(root.get("isDeleted"), false));

            // Only active products by default
            predicates.add(cb.equal(root.get("status"), ProductStatus.ACTIVE));

            if (StringUtils.hasText(filter.getKeyword())) {
                String pattern = "%" + filter.getKeyword().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("sku")), pattern)
                ));
            }

            if (filter.getCategoryId() != null) {
                predicates.add(cb.or(
                        cb.equal(root.get("category").get("id"), filter.getCategoryId()),
                        cb.equal(root.get("category").get("parent").get("id"), filter.getCategoryId())
                ));
            }

            if (filter.getBrandId() != null) {
                predicates.add(cb.equal(root.get("brand").get("id"), filter.getBrandId()));
            }

            if (filter.getShopId() != null) {
                predicates.add(cb.equal(root.get("shop").get("id"), filter.getShopId()));
            }

            if (filter.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
            }

            if (filter.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
            }

            if (filter.getMinRating() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("averageRating"), new BigDecimal(filter.getMinRating())));
            }

            if (filter.getIsFeatured() != null && filter.getIsFeatured()) {
                predicates.add(cb.equal(root.get("isFeatured"), true));
            }

            if (filter.getInStock() != null && filter.getInStock()) {
                predicates.add(cb.greaterThan(root.get("quantity"), 0));
            }

            if (filter.getTags() != null && !filter.getTags().isEmpty()) {
                Join<Object, Object> tagJoin = root.join("tags", JoinType.LEFT);
                predicates.add(tagJoin.get("name").in(filter.getTags()));
                if (query != null) {
                    query.distinct(true);
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Sort buildSort(String sortBy, String sortDirection) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String property;
        switch (sortBy != null ? sortBy : "createdAt") {
            case "price":
                property = "price";
                break;
            case "name":
                property = "name";
                break;
            case "rating":
                property = "averageRating";
                break;
            case "sold":
                property = "totalSold";
                break;
            case "views":
                property = "viewCount";
                break;
            default:
                property = "createdAt";
                break;
        }
        return Sort.by(direction, property);
    }

    private PageResponse<ProductResponse> toPageResponse(Page<Product> page) {
        List<ProductResponse> content = page.getContent().stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());

        return PageResponse.<ProductResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}
