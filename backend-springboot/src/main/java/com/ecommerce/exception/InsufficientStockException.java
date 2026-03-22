package com.ecommerce.exception;

public class InsufficientStockException extends RuntimeException {
    private String productName;
    private Integer requestedQuantity;
    private Integer availableQuantity;

    public InsufficientStockException(String productName, Integer requestedQuantity, Integer availableQuantity) {
        super(String.format("Insufficient stock for '%s'. Requested: %d, Available: %d", 
            productName, requestedQuantity, availableQuantity));
        this.productName = productName;
        this.requestedQuantity = requestedQuantity;
        this.availableQuantity = availableQuantity;
    }

    public String getProductName() { return productName; }
    public Integer getRequestedQuantity() { return requestedQuantity; }
    public Integer getAvailableQuantity() { return availableQuantity; }
}
