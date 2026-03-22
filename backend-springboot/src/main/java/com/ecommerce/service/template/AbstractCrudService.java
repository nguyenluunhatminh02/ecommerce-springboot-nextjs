package com.ecommerce.service.template;

import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Template Method Pattern: Defines the skeleton of CRUD operations.
 * Subclasses override specific steps (mapping, validation, pre/post hooks)
 * while the overall algorithm structure remains fixed.
 *
 * @param <E>   Entity type
 * @param <ID>  Entity ID type
 * @param <REQ> Request DTO type
 * @param <RES> Response DTO type
 */
@Slf4j
public abstract class AbstractCrudService<E, ID, REQ, RES> {

    /**
     * Template method for creating an entity.
     * Steps: validate → map → preSave hook → save → postSave hook → map to response
     */
    @Transactional
    public RES create(REQ request) {
        log.debug("Creating new {} entity", getEntityName());
        validateCreate(request);
        E entity = mapToEntity(request);
        beforeCreate(entity, request);
        entity = getRepository().save(entity);
        afterCreate(entity, request);
        log.info("{} entity created successfully", getEntityName());
        return mapToResponse(entity);
    }

    /**
     * Template method for getting an entity by ID.
     */
    @Transactional(readOnly = true)
    public RES getById(ID id) {
        E entity = getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), "id", id));
        return mapToResponse(entity);
    }

    /**
     * Template method for listing all entities with pagination.
     */
    @Transactional(readOnly = true)
    public PageResponse<RES> getAll(Pageable pageable) {
        Page<E> page = getRepository().findAll(pageable);
        return toPageResponse(page);
    }

    /**
     * Template method for updating an entity.
     * Steps: find → validate → apply updates → preSave hook → save → postSave hook → map
     */
    @Transactional
    public RES update(ID id, REQ request) {
        log.debug("Updating {} entity with id: {}", getEntityName(), id);
        E entity = getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), "id", id));
        validateUpdate(id, request);
        applyUpdates(entity, request);
        beforeUpdate(entity, request);
        entity = getRepository().save(entity);
        afterUpdate(entity, request);
        log.info("{} entity updated: {}", getEntityName(), id);
        return mapToResponse(entity);
    }

    /**
     * Template method for deleting an entity.
     */
    @Transactional
    public void delete(ID id) {
        log.debug("Deleting {} entity with id: {}", getEntityName(), id);
        E entity = getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), "id", id));
        beforeDelete(entity);
        getRepository().delete(entity);
        afterDelete(entity);
        log.info("{} entity deleted: {}", getEntityName(), id);
    }

    // ================== Abstract methods (must override) ==================

    protected abstract JpaRepository<E, ID> getRepository();
    protected abstract E mapToEntity(REQ request);
    protected abstract RES mapToResponse(E entity);
    protected abstract void applyUpdates(E entity, REQ request);
    protected abstract String getEntityName();

    // ================== Hook methods (optional override) ==================

    protected void validateCreate(REQ request) { /* no-op by default */ }
    protected void validateUpdate(ID id, REQ request) { /* no-op by default */ }
    protected void beforeCreate(E entity, REQ request) { /* no-op by default */ }
    protected void afterCreate(E entity, REQ request) { /* no-op by default */ }
    protected void beforeUpdate(E entity, REQ request) { /* no-op by default */ }
    protected void afterUpdate(E entity, REQ request) { /* no-op by default */ }
    protected void beforeDelete(E entity) { /* no-op by default */ }
    protected void afterDelete(E entity) { /* no-op by default */ }

    // ================== Helpers ==================

    protected PageResponse<RES> toPageResponse(Page<E> page) {
        List<RES> content = page.getContent().stream().map(this::mapToResponse).toList();
        return PageResponse.<RES>builder()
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
