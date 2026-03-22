package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.entity.SupportTicket;
import com.ecommerce.entity.TicketMessage;
import com.ecommerce.enums.TicketPriority;
import com.ecommerce.enums.TicketStatus;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.SupportTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/support")
@RequiredArgsConstructor
public class SupportTicketController {

    private final SupportTicketService supportTicketService;

    @PostMapping("/tickets")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SupportTicket>> createTicket(
            @CurrentUser UserPrincipal principal,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(defaultValue = "MEDIUM") TicketPriority priority) {
        SupportTicket ticket = supportTicketService.createTicket(
            principal.getId(), subject, message, orderId, priority);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Ticket created", ticket));
    }

    @PostMapping("/tickets/{id}/reply")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TicketMessage>> replyToTicket(
            @CurrentUser UserPrincipal principal,
            @PathVariable UUID id,
            @RequestParam String message,
            @RequestParam(required = false) List<String> attachments) {
        TicketMessage reply = supportTicketService.replyToTicket(id, principal.getId(), message, attachments);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Reply added", reply));
    }

    @GetMapping("/tickets")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<SupportTicket>>> getMyTickets(
            @CurrentUser UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            supportTicketService.getUserTickets(principal.getId(), PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/tickets/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SupportTicket>> getTicket(
            @CurrentUser UserPrincipal principal,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(supportTicketService.getTicketById(id)));
    }

    @GetMapping("/tickets/{id}/messages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TicketMessage>>> getTicketMessages(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(supportTicketService.getTicketMessages(id)));
    }

    @PutMapping("/tickets/{id}/close")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> closeTicket(
            @CurrentUser UserPrincipal principal,
            @PathVariable UUID id) {
        supportTicketService.updateTicketStatus(id, TicketStatus.CLOSED);
        return ResponseEntity.ok(ApiResponse.success("Ticket closed", null));
    }

    // Admin endpoints
    @GetMapping("/admin/tickets")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<SupportTicket>>> getAllTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            supportTicketService.getAllTickets(status, priority, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/admin/tickets/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> assignTicket(
            @PathVariable UUID id,
            @RequestParam UUID agentId) {
        supportTicketService.assignTicket(id, agentId);
        return ResponseEntity.ok(ApiResponse.success("Ticket assigned", null));
    }

    @PutMapping("/admin/tickets/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateTicketStatus(
            @PathVariable UUID id,
            @RequestParam TicketStatus status) {
        supportTicketService.updateTicketStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Ticket status updated", null));
    }

    @PutMapping("/admin/tickets/{id}/priority")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateTicketPriority(
            @PathVariable UUID id,
            @RequestParam TicketPriority priority) {
        supportTicketService.updateTicketPriority(id, priority);
        return ResponseEntity.ok(ApiResponse.success("Ticket priority updated", null));
    }
}
