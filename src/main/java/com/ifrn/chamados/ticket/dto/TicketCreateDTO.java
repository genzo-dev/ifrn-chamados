package com.ifrn.chamados.ticket.dto;

import com.ifrn.chamados.common.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TicketCreateDTO(
    @NotBlank(message = "O título do chamado é obrigatório")
    @Size(max = 255) String title,

    @NotBlank(message = "A descrição do chamado é obrigatória")
    String description,

    @NotBlank(message = "O local é obrigatório")
    @Size(max = 255) String location,

    @NotNull(message = "O ID da categoria é obrigatório")
    @Positive Long categoryId,

    Priority priority
) {}
