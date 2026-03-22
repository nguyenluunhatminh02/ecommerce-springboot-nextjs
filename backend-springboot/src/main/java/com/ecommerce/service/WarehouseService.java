package com.ecommerce.service;

import com.ecommerce.dto.request.CreateWarehouseRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.WarehouseResponse;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductVariant;
import com.ecommerce.entity.Warehouse;
import com.ecommerce.entity.WarehouseStock;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.WarehouseRepository;
import com.ecommerce.repository.WarehouseStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseStockRepository warehouseStockRepository;
    private final ProductRepository productRepository;

    public WarehouseResponse createWarehouse(CreateWarehouseRequest request) {
        log.info("Creating warehouse: {}", request.getName());

        if (warehouseRepository.existsByCode(request.getCode())) {
            throw new BadRequestException("Warehouse with code " + request.getCode() + " already exists");
        }

        Warehouse warehouse = new Warehouse();
        warehouse.setName(request.getName());
        warehouse.setCode(request.getCode());
        warehouse.setDescription(request.getDescription());
        warehouse.setAddressLine1(request.getAddressLine1());
        warehouse.setAddressLine2(request.getAddressLine2());
        warehouse.setCity(request.getCity());
        warehouse.setState(request.getState());
        warehouse.setPostalCode(request.getPostalCode());
        warehouse.setCountry(request.getCountry());
        warehouse.setPhone(request.getPhone());
        warehouse.setEmail(request.getEmail());
        warehouse.setManagerName(request.getManagerName());
        warehouse.setManagerPhone(request.getManagerPhone());
        warehouse.setManagerEmail(request.getManagerEmail());
        warehouse.setLatitude(request.getLatitude());
        warehouse.setLongitude(request.getLongitude());
        warehouse.setTotalCapacity(request.getTotalCapacity());
        warehouse.setUsedCapacity(0.0);
        warehouse.setIsPrimary(request.getIsPrimary());
        warehouse.setPriority(request.getPriority());
        warehouse.setOperatingHours(request.getOperatingHours());
        warehouse.setWarehouseType(request.getWarehouseType());
        warehouse.setIsActive(true);

        warehouse = warehouseRepository.save(warehouse);
        log.info("Warehouse created with ID: {}", warehouse.getId());
        return mapToResponse(warehouse);
    }

    public WarehouseResponse updateWarehouse(Long id, CreateWarehouseRequest request) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));

        if (!warehouse.getCode().equals(request.getCode()) && warehouseRepository.existsByCode(request.getCode())) {
            throw new BadRequestException("Warehouse with code " + request.getCode() + " already exists");
        }

        warehouse.setName(request.getName());
        warehouse.setCode(request.getCode());
        warehouse.setDescription(request.getDescription());
        warehouse.setAddressLine1(request.getAddressLine1());
        warehouse.setAddressLine2(request.getAddressLine2());
        warehouse.setCity(request.getCity());
        warehouse.setState(request.getState());
        warehouse.setPostalCode(request.getPostalCode());
        warehouse.setCountry(request.getCountry());
        warehouse.setPhone(request.getPhone());
        warehouse.setEmail(request.getEmail());
        warehouse.setManagerName(request.getManagerName());
        warehouse.setManagerPhone(request.getManagerPhone());
        warehouse.setManagerEmail(request.getManagerEmail());
        warehouse.setLatitude(request.getLatitude());
        warehouse.setLongitude(request.getLongitude());
        warehouse.setTotalCapacity(request.getTotalCapacity());
        warehouse.setIsPrimary(request.getIsPrimary());
        warehouse.setPriority(request.getPriority());
        warehouse.setOperatingHours(request.getOperatingHours());
        warehouse.setWarehouseType(request.getWarehouseType());

        warehouse = warehouseRepository.save(warehouse);
        return mapToResponse(warehouse);
    }

    @Transactional(readOnly = true)
    public WarehouseResponse getWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));
        return mapToResponse(warehouse);
    }

    @Transactional(readOnly = true)
    public WarehouseResponse getWarehouseByCode(String code) {
        Warehouse warehouse = warehouseRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "code", code));
        return mapToResponse(warehouse);
    }

    @Transactional(readOnly = true)
    public PageResponse<WarehouseResponse> getAllWarehouses(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Warehouse> warehouses = warehouseRepository.findAll(pageable);

        List<WarehouseResponse> content = warehouses.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.<WarehouseResponse>builder()
                .content(content)
                .page(warehouses.getNumber())
                .size(warehouses.getSize())
                .totalElements(warehouses.getTotalElements())
                .totalPages(warehouses.getTotalPages())
                .first(warehouses.isFirst())
                .last(warehouses.isLast())
                .hasNext(warehouses.hasNext())
                .hasPrevious(warehouses.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> getActiveWarehouses() {
        return warehouseRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void toggleWarehouseStatus(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));
        warehouse.setIsActive(!warehouse.getIsActive());
        warehouseRepository.save(warehouse);
        log.info("Warehouse {} status changed to: {}", id, warehouse.getIsActive());
    }

    public void deleteWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));

        List<WarehouseStock> stocks = warehouseStockRepository.findByWarehouseId(id);
        long stockCount = stocks.stream().filter(s -> s.getQuantity() > 0).count();
        if (stockCount > 0) {
            throw new BadRequestException("Cannot delete warehouse with existing stock. Transfer stock first.");
        }

        warehouseRepository.delete(warehouse);
        log.info("Warehouse deleted: {}", id);
    }

    public void setPrimaryWarehouse(Long id) {
        List<Warehouse> allWarehouses = warehouseRepository.findAll();
        allWarehouses.forEach(w -> w.setIsPrimary(false));
        warehouseRepository.saveAll(allWarehouses);

        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));
        warehouse.setIsPrimary(true);
        warehouseRepository.save(warehouse);
        log.info("Primary warehouse set to: {}", id);
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> getNearbyWarehouses(Double latitude, Double longitude, Double radiusKm) {
        return warehouseRepository.findNearestAvailableWarehouses(latitude, longitude).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Stock Management
    public void updateStock(Long warehouseId, UUID productId, UUID variantId, Integer quantity) {
        log.info("Updating stock - warehouse:{}, product:{}, variant:{}, qty:{}",
                warehouseId, productId, variantId, quantity);

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", warehouseId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        WarehouseStock stock;
        if (variantId != null) {
            stock = warehouseStockRepository.findByWarehouseIdAndProductVariantId(warehouseId, variantId)
                    .orElse(null);
        } else {
            stock = warehouseStockRepository.findByWarehouseIdAndProductId(warehouseId, productId)
                    .orElse(null);
        }

        if (stock == null) {
            stock = new WarehouseStock();
            stock.setWarehouse(warehouse);
            stock.setProduct(product);
            stock.setQuantity(0);
            stock.setReservedQuantity(0);
        }

        stock.setQuantity(stock.getQuantity() + quantity);
        if (stock.getQuantity() < 0) {
            throw new BadRequestException("Insufficient stock in warehouse");
        }

        warehouseStockRepository.save(stock);
        log.info("Stock updated successfully");
    }

    @Transactional(readOnly = true)
    public Integer getTotalStock(UUID productId) {
        Integer total = warehouseStockRepository.getTotalAvailableQuantity(productId);
        return total != null ? total : 0;
    }

    @Transactional(readOnly = true)
    public List<WarehouseStock> getLowStockItems(Long warehouseId) {
        return warehouseStockRepository.findLowStockItems(warehouseId);
    }

    @Transactional(readOnly = true)
    public List<WarehouseStock> getItemsNeedingReorder() {
        return warehouseStockRepository.findItemsNeedingReorder();
    }

    private WarehouseResponse mapToResponse(Warehouse warehouse) {
        return WarehouseResponse.builder()
                .id(warehouse.getId())
                .name(warehouse.getName())
                .code(warehouse.getCode())
                .description(warehouse.getDescription())
                .addressLine1(warehouse.getAddressLine1())
                .addressLine2(warehouse.getAddressLine2())
                .city(warehouse.getCity())
                .state(warehouse.getState())
                .postalCode(warehouse.getPostalCode())
                .country(warehouse.getCountry())
                .phone(warehouse.getPhone())
                .email(warehouse.getEmail())
                .managerName(warehouse.getManagerName())
                .managerPhone(warehouse.getManagerPhone())
                .managerEmail(warehouse.getManagerEmail())
                .latitude(warehouse.getLatitude())
                .longitude(warehouse.getLongitude())
                .totalCapacity(warehouse.getTotalCapacity())
                .usedCapacity(warehouse.getUsedCapacity())
                .availableCapacity(warehouse.getTotalCapacity() - warehouse.getUsedCapacity())
                .isPrimary(warehouse.getIsPrimary())
                .priority(warehouse.getPriority())
                .operatingHours(warehouse.getOperatingHours())
                .warehouseType(warehouse.getWarehouseType())
                .isActive(warehouse.getIsActive())
                .createdAt(warehouse.getCreatedAt())
                .updatedAt(warehouse.getUpdatedAt())
                .build();
    }
}
