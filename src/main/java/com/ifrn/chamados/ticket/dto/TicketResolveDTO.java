package com.ifrn.chamados.ticket.dto;

import jakarta.validation.constraints.NotBlank;

public record TicketResolveDTO(
    @NotBlank(message = "A descrição da solução é obrigatória") String solution
) {}
