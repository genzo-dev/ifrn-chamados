package com.ifrn.chamados.interaction.dto;

import jakarta.validation.constraints.NotBlank;

public record InteractionCreateDTO(
    @NotBlank(message = "O texto da interação é obrigatório") String text
) {}
