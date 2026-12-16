package com.ifrn.chamados.interaction.dto;

import java.time.LocalDateTime;

public record InteractionResponseDTO(
    Long id,
    String text,
    LocalDateTime dateTime,
    Long authorId,
    String authorName
) {}
