package com.ecommerce.repository;

import com.ecommerce.entity.SupportTicket;
import com.ecommerce.enums.TicketPriority;
import com.ecommerce.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {
    Optional<SupportTicket> findByTicketNumber(String ticketNumber);
    Page<SupportTicket> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    Page<SupportTicket> findByStatus(TicketStatus status, Pageable pageable);
    Page<SupportTicket> findByPriority(TicketPriority priority, Pageable pageable);
    Page<SupportTicket> findByStatusAndPriority(TicketStatus status, TicketPriority priority, Pageable pageable);
    Page<SupportTicket> findByAssignedToOrderByCreatedAtDesc(String assignedTo, Pageable pageable);
    long countByStatus(TicketStatus status);

    @Query("SELECT tm FROM TicketMessage tm WHERE tm.ticket.id = :ticketId ORDER BY tm.createdAt ASC")
    List<com.ecommerce.entity.TicketMessage> findMessagesByTicketId(@Param("ticketId") UUID ticketId);
}
