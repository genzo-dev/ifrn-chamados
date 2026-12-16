package com.ifrn.chamados.interaction;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ifrn.chamados.interaction.dto.InteractionCreateDTO;
import com.ifrn.chamados.interaction.dto.InteractionResponseDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ticket")
@RequiredArgsConstructor
public class InteractionController {
    private final InteractionService interactionService;

    @PostMapping("/{id}/interaction")
    @ResponseStatus(HttpStatus.CREATED)
    public InteractionResponseDTO create(@PathVariable Long id, @Valid @RequestBody InteractionCreateDTO request) {
        return interactionService.create(id, request);
    }
}
