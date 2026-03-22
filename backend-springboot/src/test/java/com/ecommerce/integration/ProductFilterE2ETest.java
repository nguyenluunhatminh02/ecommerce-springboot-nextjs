package com.ecommerce.integration;

import com.ecommerce.config.DataSeeder;
import com.ecommerce.entity.Brand;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.Shop;
import com.ecommerce.entity.User;
import com.ecommerce.enums.AuthProvider;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.enums.Role;
import com.ecommerce.repository.BrandRepository;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ShopRepository;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductFilterE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private DataSeeder dataSeeder;

    private Category rootCategory;
        private Category childCategory;
        private Category siblingCategory;

    @BeforeEach
    void setUp() {
                productRepository.deleteAllInBatch();
                brandRepository.deleteAllInBatch();
                shopRepository.deleteAllInBatch();
                categoryRepository.deleteAllInBatch();
                userRepository.deleteAllInBatch();

        User seller = userRepository.save(User.builder()
                .email("seller@test.com")
                .password("encoded")
                .firstName("Seller")
                .lastName("Test")
                .phone("0909000000")
                .role(Role.ROLE_SELLER)
                .authProvider(AuthProvider.LOCAL)
                .isEmailVerified(true)
                .isPhoneVerified(true)
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .twoFactorEnabled(false)
                .build());

        Shop shop = shopRepository.save(Shop.builder()
                .user(seller)
                .name("Test Shop")
                .slug("test-shop")
                .description("Shop for tests")
                .email("seller@test.com")
                .phone("0909000000")
                .city("HCM")
                .country("Vietnam")
                .isActive(true)
                .isVerified(true)
                .isFeatured(true)
                .averageRating(BigDecimal.valueOf(4.5))
                .totalProducts(1)
                .totalFollowers(0)
                .totalOrders(0L)
                .totalRevenue(BigDecimal.ZERO)
                .commissionRate(BigDecimal.valueOf(5))
                .build());

        Brand brand = brandRepository.save(Brand.builder()
                .name("Test Brand")
                .slug("test-brand")
                .description("Brand for tests")
                .isActive(true)
                .isFeatured(true)
                .sortOrder(0)
                .build());

        rootCategory = categoryRepository.save(Category.builder()
                .name("Electronics")
                .slug("electronics")
                .description("Root category")
                .level(0)
                .isActive(true)
                .isFeatured(true)
                .sortOrder(0)
                .build());

        childCategory = categoryRepository.save(Category.builder()
                .name("Smartphones")
                .slug("smartphones")
                .description("Child category")
                .parent(rootCategory)
                .level(1)
                .isActive(true)
                .isFeatured(true)
                .sortOrder(0)
                .build());

        siblingCategory = categoryRepository.save(Category.builder()
                .name("Laptops")
                .slug("laptops")
                .description("Sibling category")
                .parent(rootCategory)
                .level(1)
                .isActive(true)
                .isFeatured(true)
                .sortOrder(1)
                .build());

        productRepository.save(Product.builder()
                .name("Phone under root filter")
                .slug("phone-under-root-filter")
                .sku("SKU-ROOT-001")
                .shortDescription("Visible through root category filter")
                .description("Visible through root category filter")
                .price(BigDecimal.valueOf(100))
                .compareAtPrice(BigDecimal.valueOf(120))
                .costPrice(BigDecimal.valueOf(70))
                .currency("USD")
                .quantity(10)
                .lowStockThreshold(2)
                .status(ProductStatus.ACTIVE)
                .isFeatured(true)
                .isDigital(false)
                .requiresShipping(true)
                .isTaxable(true)
                .averageRating(BigDecimal.valueOf(4.5))
                .totalReviews(12)
                .totalSold(100)
                .viewCount(300L)
                .category(childCategory)
                .brand(brand)
                .shop(shop)
                .build());

        productRepository.save(Product.builder()
                .name("Laptop outside child filter")
                .slug("laptop-outside-child-filter")
                .sku("SKU-ROOT-002")
                .shortDescription("Should not appear for smartphone filter")
                .description("Should not appear for smartphone filter")
                .price(BigDecimal.valueOf(200))
                .compareAtPrice(BigDecimal.valueOf(240))
                .costPrice(BigDecimal.valueOf(150))
                .currency("USD")
                .quantity(8)
                .lowStockThreshold(2)
                .status(ProductStatus.ACTIVE)
                .isFeatured(false)
                .isDigital(false)
                .requiresShipping(true)
                .isTaxable(true)
                .averageRating(BigDecimal.valueOf(4.1))
                .totalReviews(7)
                .totalSold(45)
                .viewCount(140L)
                .category(siblingCategory)
                .brand(brand)
                .shop(shop)
                .build());
    }

    @Test
    void rootCategoryFilterIncludesProductsFromChildCategories() throws Exception {
        mockMvc.perform(get("/api/v1/products/filter")
                        .param("categoryId", rootCategory.getId().toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.data.totalElements", is(2)))
                .andExpect(jsonPath("$.data.content[*].name", hasItems(
                        "Phone under root filter",
                        "Laptop outside child filter"
                )));
    }

        @Test
        void childCategoryFilterDoesNotIncludeSiblingProducts() throws Exception {
                mockMvc.perform(get("/api/v1/products/filter")
                                                .param("categoryId", childCategory.getId().toString())
                                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.data.totalElements", is(1)))
                                .andExpect(jsonPath("$.data.content[0].name", is("Phone under root filter")));
        }
}