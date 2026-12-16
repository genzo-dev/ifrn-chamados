package com.ifrn.chamados.ticket.dto;

import com.ifrn.chamados.common.enums.Priority;
import com.ifrn.chamados.common.enums.Status;

import java.time.LocalDateTime;

public record TicketResponseDTO(
    Long id,
    String title,
    String description,
    String location,
    Priority priority,
    Status status,
    LocalDateTime openingDate,
    LocalDateTime closingDate,
    String solution,
    Long requesterId,
    String requesterName,
    Long categoryId,
    String categoryName,
    Long technicianId,
    String technicianName
) {}
