package com.ecommerce.service;

import com.ecommerce.dto.request.ScrapedProductDTO;
import com.ecommerce.dto.request.ScrapedReviewDTO;
import com.ecommerce.entity.*;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataSeedingService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ShopRepository shopRepository;
    private final ProductImageRepository productImageRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    // Statistics
    private final AtomicInteger productsSeeded = new AtomicInteger(0);
    private final AtomicInteger reviewsSeeded = new AtomicInteger(0);
    private final AtomicInteger duplicatesSkipped = new AtomicInteger(0);

    // Cache to avoid repeated DB lookups
    private final ConcurrentHashMap<String, Category> categoryCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Brand> brandCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Shop> shopCache = new ConcurrentHashMap<>();

    // Category name mapping from Vietnamese/scraped to existing categories
    private static final Map<String, String> CATEGORY_MAPPING = Map.ofEntries(
            Map.entry("điện thoại", "Electronics"),
            Map.entry("smartphone", "Electronics"),
            Map.entry("laptop", "Laptops"),
            Map.entry("thời trang nam", "Men's Clothing"),
            Map.entry("thời trang nữ", "Women's Clothing"),
            Map.entry("fashion", "Fashion"),
            Map.entry("đồ gia dụng", "Home & Kitchen"),
            Map.entry("home appliance", "Home & Kitchen"),
            Map.entry("mỹ phẩm", "Beauty & Health"),
            Map.entry("beauty", "Beauty & Health"),
            Map.entry("phụ kiện", "Accessories"),
            Map.entry("headphones", "Headphones"),
            Map.entry("thể thao", "Sports & Outdoors"),
            Map.entry("sports", "Sports & Outdoors"),
            Map.entry("sách", "Books & Stationery"),
            Map.entry("books", "Books & Stationery"),
            Map.entry("electronics", "Electronics"),
            Map.entry("home & kitchen", "Home & Kitchen"),
            Map.entry("beauty & health", "Beauty & Health"),
            Map.entry("sports & outdoors", "Sports & Outdoors"),
            Map.entry("books & stationery", "Books & Stationery"),
            Map.entry("toys & games", "Toys & Games"),
            Map.entry("pet supplies", "Pet Supplies")
    );

    @Transactional
    public Product seedScrapedProduct(ScrapedProductDTO dto) {
        // Check for duplicates
        String slug = dto.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = slugify(dto.getName()) + "-" + dto.getSource() + "-" + dto.getSourceId();
        }

        if (productRepository.existsBySlug(slug)) {
            duplicatesSkipped.incrementAndGet();
            log.debug("Skipping duplicate product: {}", slug);
            return null;
        }

        // Resolve category
        Category category = resolveCategory(dto.getCategoryName());
        if (category == null) {
            log.warn("Could not resolve category for: {}", dto.getCategoryName());
            return null;
        }

        // Resolve brand
        Brand brand = resolveBrand(dto.getBrandName());

        // Resolve shop
        Shop shop = resolveShop(dto.getShopName(), dto.getShopLocation());
        if (shop == null) {
            log.warn("Could not resolve shop for: {}", dto.getShopName());
            return null;
        }

        // Create product
        BigDecimal price = BigDecimal.valueOf(dto.getPrice()).setScale(2, RoundingMode.HALF_UP);
        String sku = "SCR-" + dto.getSource().toUpperCase().charAt(0) + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Product product = Product.builder()
                .name(dto.getName())
                .slug(slug)
                .sku(sku)
                .shortDescription(dto.getShortDescription() != null ? dto.getShortDescription() : dto.getName())
                .description(dto.getDescription() != null ? dto.getDescription() : dto.getName())
                .price(price)
                .compareAtPrice(dto.getOriginalPrice() != null ? BigDecimal.valueOf(dto.getOriginalPrice()).setScale(2, RoundingMode.HALF_UP) : null)
                .costPrice(price.multiply(BigDecimal.valueOf(0.6)).setScale(2, RoundingMode.HALF_UP))
                .currency("USD")
                .quantity(dto.getQuantity() != null ? dto.getQuantity() : 100)
                .lowStockThreshold(10)
                .status(ProductStatus.ACTIVE)
                .isFeatured(dto.getTotalSold() > 10000)
                .isDigital(false)
                .requiresShipping(true)
                .isTaxable(true)
                .averageRating(dto.getRating() != null ? BigDecimal.valueOf(dto.getRating()).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .totalReviews(dto.getTotalReviews() != null ? dto.getTotalReviews() : 0)
                .totalSold(dto.getTotalSold() != null ? dto.getTotalSold() : 0)
                .viewCount((long) (dto.getTotalSold() != null ? dto.getTotalSold() * 5 : 0))
                .category(category)
                .shop(shop)
                .brand(brand)
                .metaTitle(dto.getName().length() > 200 ? dto.getName().substring(0, 200) : dto.getName())
                .metaDescription(dto.getShortDescription() != null && dto.getShortDescription().length() > 500
                        ? dto.getShortDescription().substring(0, 500)
                        : dto.getShortDescription())
                .build();

        product = productRepository.save(product);

        // Save images
        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            int sortOrder = 0;
            for (String imageUrl : dto.getImages()) {
                if (imageUrl != null && !imageUrl.isBlank()) {
                    ProductImage image = ProductImage.builder()
                            .product(product)
                            .url(imageUrl)
                            .altText(dto.getName())
                            .sortOrder(sortOrder)
                            .isPrimary(sortOrder == 0)
                            .build();
                    productImageRepository.save(image);
                    sortOrder++;
                }
            }
        }

        int count = productsSeeded.incrementAndGet();
        if (count % 50 == 0) {
            log.info("Scraped products seeded: {} (skipped {} duplicates)", count, duplicatesSkipped.get());
        }

        return product;
    }

    @Transactional
    public Review seedScrapedReview(ScrapedReviewDTO dto) {
        // Find product by source ID in slug
        List<Product> products = productRepository.findBySlugContaining(dto.getSourceProductId());
        if (products.isEmpty()) {
            log.debug("No product found for review source: {}", dto.getSourceProductId());
            return null;
        }

        Product product = products.get(0);

        // Pick a random customer to be the reviewer
        List<User> customers = userRepository.findByRoleName("ROLE_CUSTOMER");
        if (customers.isEmpty()) return null;
        User reviewer = customers.get(new Random().nextInt(customers.size()));

        Review review = Review.builder()
                .product(product)
                .user(reviewer)
                .rating(dto.getRating() != null ? Math.max(1, Math.min(5, dto.getRating())) : 5)
                .title(dto.getComment() != null && dto.getComment().length() > 50
                        ? dto.getComment().substring(0, 50) : dto.getComment())
                .comment(dto.getComment())
                .isVerifiedPurchase(dto.getIsVerified() != null && dto.getIsVerified())
                .isApproved(true)
                .helpfulCount(new Random().nextInt(50))
                .build();

        review = reviewRepository.save(review);
        reviewsSeeded.incrementAndGet();
        return review;
    }

    public Map<String, Object> getStats() {
        return Map.of(
                "productsSeeded", productsSeeded.get(),
                "reviewsSeeded", reviewsSeeded.get(),
                "duplicatesSkipped", duplicatesSkipped.get(),
                "categoryCacheSize", categoryCache.size(),
                "brandCacheSize", brandCache.size(),
                "shopCacheSize", shopCache.size()
        );
    }

    public void resetStats() {
        productsSeeded.set(0);
        reviewsSeeded.set(0);
        duplicatesSkipped.set(0);
    }

    // ─── Helper methods ──────────────────────────────────────────────────────

    private Category resolveCategory(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) return getDefaultCategory();

        String normalizedName = categoryName.toLowerCase().trim();

        return categoryCache.computeIfAbsent(normalizedName, key -> {
            // Try mapping
            String mappedName = CATEGORY_MAPPING.getOrDefault(key, categoryName);

            // Search by name
            Optional<Category> found = categoryRepository.findByNameIgnoreCase(mappedName);
            if (found.isPresent()) return found.get();

            // Search by slug
            String slug = slugify(mappedName);
            Optional<Category> bySlug = categoryRepository.findBySlug(slug);
            if (bySlug.isPresent()) return bySlug.get();

            // Try parent category mapping
            for (Map.Entry<String, String> entry : CATEGORY_MAPPING.entrySet()) {
                if (mappedName.toLowerCase().contains(entry.getKey())) {
                    Optional<Category> parent = categoryRepository.findByNameIgnoreCase(entry.getValue());
                    if (parent.isPresent()) return parent.get();
                }
            }

            // Fallback to first active category
            return getDefaultCategory();
        });
    }

    private Category getDefaultCategory() {
        return categoryRepository.findAll().stream()
                .filter(c -> Boolean.TRUE.equals(c.getIsActive()))
                .findFirst()
                .orElse(null);
    }

    private Brand resolveBrand(String brandName) {
        if (brandName == null || brandName.isBlank()) return null;

        String normalizedName = brandName.toLowerCase().trim();

        return brandCache.computeIfAbsent(normalizedName, key -> {
            Optional<Brand> found = brandRepository.findByNameIgnoreCase(brandName);
            if (found.isPresent()) return found.get();

            // Create new brand
            Brand newBrand = Brand.builder()
                    .name(brandName)
                    .slug(slugify(brandName))
                    .description(brandName + " - Imported brand")
                    .isActive(true)
                    .isFeatured(false)
                    .sortOrder(100)
                    .build();

            try {
                return brandRepository.save(newBrand);
            } catch (Exception e) {
                // Slug conflict
                return brandRepository.findByNameIgnoreCase(brandName).orElse(null);
            }
        });
    }

    private Shop resolveShop(String shopName, String location) {
        if (shopName == null || shopName.isBlank()) return getDefaultShop();

        String normalizedName = shopName.toLowerCase().trim();

        return shopCache.computeIfAbsent(normalizedName, key -> {
            Optional<Shop> found = shopRepository.findByNameIgnoreCase(shopName);
            if (found.isPresent()) return found.get();

            // Use default shop since creating a new Shop requires a seller User
            return getDefaultShop();
        });
    }

    private Shop getDefaultShop() {
        return shopRepository.findAll().stream()
                .filter(s -> Boolean.TRUE.equals(s.getIsActive()))
                .findFirst()
                .orElse(null);
    }

    private String slugify(String text) {
        if (text == null) return "";
        String slug = text.toLowerCase()
                .replaceAll("[àáảãạăằắẳẵặâầấẩẫậ]", "a")
                .replaceAll("[èéẻẽẹêềếểễệ]", "e")
                .replaceAll("[ìíỉĩị]", "i")
                .replaceAll("[òóỏõọôồốổỗộơờớởỡợ]", "o")
                .replaceAll("[ùúủũụưừứửữự]", "u")
                .replaceAll("[ỳýỷỹỵ]", "y")
                .replaceAll("[đ]", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("[\\s-]+", "-")
                .replaceAll("^-|-$", "");
        return slug.length() > 600 ? slug.substring(0, 600) : slug;
    }
}
