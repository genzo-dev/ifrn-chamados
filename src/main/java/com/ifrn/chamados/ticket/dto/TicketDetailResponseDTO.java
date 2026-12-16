package com.ifrn.chamados.ticket.dto;


import com.ifrn.chamados.common.enums.Priority;
import com.ifrn.chamados.common.enums.Status;
import com.ifrn.chamados.interaction.dto.InteractionResponseDTO;

import java.time.LocalDateTime;
import java.util.List;

public record TicketDetailResponseDTO(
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
    String technicianName,
    List<InteractionResponseDTO> interactions
) {}
