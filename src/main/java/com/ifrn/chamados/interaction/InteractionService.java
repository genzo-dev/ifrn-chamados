package com.ifrn.chamados.interaction;

import java.time.LocalDateTime;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifrn.chamados.common.enums.Status;
import com.ifrn.chamados.common.enums.UserType;
import com.ifrn.chamados.common.exception.InvalidStateException;
import com.ifrn.chamados.interaction.dto.InteractionCreateDTO;
import com.ifrn.chamados.interaction.dto.InteractionResponseDTO;
import com.ifrn.chamados.ticket.Ticket;
import com.ifrn.chamados.ticket.TicketAccess;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InteractionService {
    private final InteractionRepository interactionRepository;
    private final InteractionMapper interactionMapper;
    private final TicketAccess ticketAccess;

    @PreAuthorize("hasAnyRole('SOLICITANTE', 'TECNICO')")
    @Transactional
    public InteractionResponseDTO create(Long ticketId, InteractionCreateDTO request) {
        TicketAccess.LockedTicket access = ticketAccess.lockForMutation(ticketId);
        Ticket ticket = access.ticket();
        if (access.actor().getUserType() == UserType.TECNICO) {
            ticketAccess.requireAssignedTechnician(ticket, access.actor());
        }
        if (ticket.getStatus() == Status.CANCELADO || ticket.getStatus() == Status.RESOLVIDO) {
            throw new InvalidStateException("Não é possível registrar interações em chamados encerrados.");
        }

        Interaction interaction = interactionMapper.toEntity(request);
        interaction.setTicket(ticket);
        interaction.setUser(access.actor());
        interaction.setDateTime(LocalDateTime.now());
        return interactionMapper.toResponse(interactionRepository.save(interaction));
    }
}
