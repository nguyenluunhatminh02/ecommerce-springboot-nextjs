package com.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateShopRequest {

    @NotBlank(message = "Shop name is required")
    @Size(max = 200)
    private String name;

    private String description;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String country;
    private String taxId;
    private String websiteUrl;
    private String facebookUrl;
    private String instagramUrl;
    private String returnPolicy;
    private String shippingPolicy;
}
