package com.ecommerce.controller;

import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductControllerTest {

    @Test
    void filterProductsMapsRequestParamsIntoFilterObject() throws Exception {
        ProductService productService = mock(ProductService.class);
        when(productService.filterProducts(any(ProductFilterRequest.class))).thenReturn(PageResponse.<ProductResponse>builder()
                .content(Collections.emptyList())
                .page(0)
                .size(20)
                .totalElements(0)
                .totalPages(0)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build());

        ProductController controller = new ProductController(productService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        UUID categoryId = UUID.randomUUID();
        UUID brandId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/products/filter")
                        .param("keyword", "camera")
                        .param("categoryId", categoryId.toString())
                        .param("brandId", brandId.toString())
                        .param("minPrice", "10")
                        .param("maxPrice", "99")
                        .param("minRating", "4")
                        .param("sortBy", "price")
                        .param("sortDirection", "asc")
                        .param("page", "2")
                        .param("size", "24"))
                .andExpect(status().isOk());

        ArgumentCaptor<ProductFilterRequest> captor = ArgumentCaptor.forClass(ProductFilterRequest.class);
        verify(productService).filterProducts(captor.capture());

        ProductFilterRequest filter = captor.getValue();
        assertThat(ReflectionTestUtils.getField(filter, "keyword")).isEqualTo("camera");
        assertThat(ReflectionTestUtils.getField(filter, "categoryId")).isEqualTo(categoryId);
        assertThat(ReflectionTestUtils.getField(filter, "brandId")).isEqualTo(brandId);
        assertThat(ReflectionTestUtils.getField(filter, "minPrice")).isEqualTo(new BigDecimal("10"));
        assertThat(ReflectionTestUtils.getField(filter, "maxPrice")).isEqualTo(new BigDecimal("99"));
        assertThat(ReflectionTestUtils.getField(filter, "minRating")).isEqualTo(4);
        assertThat(ReflectionTestUtils.getField(filter, "sortBy")).isEqualTo("price");
        assertThat(ReflectionTestUtils.getField(filter, "sortDirection")).isEqualTo("asc");
        assertThat(ReflectionTestUtils.getField(filter, "page")).isEqualTo(2);
        assertThat(ReflectionTestUtils.getField(filter, "size")).isEqualTo(24);
    }

    @Test
    void filterProductsUsesControllerDefaultsWhenParamsAreMissing() throws Exception {
        ProductService productService = mock(ProductService.class);
        when(productService.filterProducts(any(ProductFilterRequest.class))).thenReturn(PageResponse.<ProductResponse>builder()
                .content(Collections.emptyList())
                .page(0)
                .size(20)
                .totalElements(0)
                .totalPages(0)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build());

        ProductController controller = new ProductController(productService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(get("/api/v1/products/filter"))
                .andExpect(status().isOk());

        ArgumentCaptor<ProductFilterRequest> captor = ArgumentCaptor.forClass(ProductFilterRequest.class);
        verify(productService).filterProducts(captor.capture());

        ProductFilterRequest filter = captor.getValue();
        assertThat(ReflectionTestUtils.getField(filter, "keyword")).isNull();
        assertThat(ReflectionTestUtils.getField(filter, "categoryId")).isNull();
        assertThat(ReflectionTestUtils.getField(filter, "brandId")).isNull();
        assertThat(ReflectionTestUtils.getField(filter, "sortBy")).isNull();
        assertThat(ReflectionTestUtils.getField(filter, "sortDirection")).isNull();
        assertThat(ReflectionTestUtils.getField(filter, "page")).isEqualTo(0);
        assertThat(ReflectionTestUtils.getField(filter, "size")).isEqualTo(20);
    }
}