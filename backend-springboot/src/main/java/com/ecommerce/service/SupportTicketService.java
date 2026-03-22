package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.enums.TicketPriority;
import com.ecommerce.enums.TicketStatus;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.SupportTicketRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public SupportTicket createTicket(UUID userId, String subject, String message,
                                       UUID orderId, TicketPriority priority) {
        User user = userRepository.getReferenceById(userId);

        String ticketNumber = "TKT-" + System.currentTimeMillis() % 100000;

        SupportTicket ticket = SupportTicket.builder()
            .ticketNumber(ticketNumber)
            .user(user)
            .subject(subject)
            .description(message)
            .priority(priority != null ? priority : TicketPriority.MEDIUM)
            .status(TicketStatus.OPEN)
            .messages(new ArrayList<>())
            .build();

        if (orderId != null) {
            Order order = orderRepository.getReferenceById(orderId);
            ticket.setOrder(order);
        }

        TicketMessage initialMessage = TicketMessage.builder()
            .ticket(ticket)
            .sender(user)
            .message(message)
            .isInternal(false)
            .build();
        ticket.getMessages().add(initialMessage);

        ticket = supportTicketRepository.save(ticket);
        log.info("Support ticket created: {} by user: {}", ticketNumber, userId);
        return ticket;
    }

    @Transactional
    public TicketMessage replyToTicket(UUID ticketId, UUID senderId, String message, List<String> attachments) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("SupportTicket", "id", ticketId));

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BadRequestException("Cannot reply to a closed ticket");
        }

        User sender = userRepository.getReferenceById(senderId);

        TicketMessage reply = TicketMessage.builder()
            .ticket(ticket)
            .sender(sender)
            .message(message)
            .isInternal(false)
            .attachments(attachments != null ? attachments : new ArrayList<>())
            .build();

        ticket.getMessages().add(reply);
        supportTicketRepository.save(ticket);

        return reply;
    }

    @Transactional
    public void updateTicketStatus(UUID ticketId, TicketStatus status) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("SupportTicket", "id", ticketId));
        ticket.setStatus(status);
        supportTicketRepository.save(ticket);
        log.info("Ticket {} status updated to: {}", ticket.getTicketNumber(), status);
    }

    @Transactional
    public void assignTicket(UUID ticketId, UUID staffId) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("SupportTicket", "id", ticketId));
        ticket.setAssignedTo(staffId.toString());
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        supportTicketRepository.save(ticket);
    }

    @Transactional
    public void updateTicketPriority(UUID ticketId, TicketPriority priority) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("SupportTicket", "id", ticketId));
        ticket.setPriority(priority);
        supportTicketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public SupportTicket getTicketById(UUID ticketId) {
        return supportTicketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("SupportTicket", "id", ticketId));
    }

    @Transactional(readOnly = true)
    public List<TicketMessage> getTicketMessages(UUID ticketId) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("SupportTicket", "id", ticketId));
        return ticket.getMessages();
    }

    @Transactional(readOnly = true)
    public Page<SupportTicket> getUserTickets(UUID userId, Pageable pageable) {
        return supportTicketRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<SupportTicket> getAllTickets(TicketStatus status, TicketPriority priority, Pageable pageable) {
        if (status != null && priority != null) {
            return supportTicketRepository.findByStatusAndPriority(status, priority, pageable);
        } else if (status != null) {
            return supportTicketRepository.findByStatus(status, pageable);
        } else if (priority != null) {
            return supportTicketRepository.findByPriority(priority, pageable);
        }
        return supportTicketRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public long countOpenTickets() {
        return supportTicketRepository.countByStatus(TicketStatus.OPEN);
    }
}
