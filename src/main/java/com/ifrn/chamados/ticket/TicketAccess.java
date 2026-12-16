package com.ifrn.chamados.ticket;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.stereotype.Component;

import com.ifrn.chamados.auth.AuthenticatedUser;
import com.ifrn.chamados.category.CategoryRepository;
import com.ifrn.chamados.common.enums.UserType;
import com.ifrn.chamados.common.exception.ResourceNotFoundException;
import com.ifrn.chamados.users.Users;
import com.ifrn.chamados.users.UsersRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TicketAccess {
    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final UsersRepository usersRepository;

    public LockedTicket lockForMutation(Long ticketId) {
        AuthenticatedUser current = AuthenticatedUser.current();
        if (current.role() == UserType.TECNICO) {
            Long categoryId = ticketRepository.findCategoryId(ticketId).orElseThrow(this::missingTicket);
            categoryRepository.findByIdForUpdate(categoryId).orElseThrow(this::missingTicket);
        }
        Users actor = lockActor(current);
        Ticket ticket = ticketRepository.findByIdForUpdate(ticketId).orElseThrow(this::missingTicket);

        switch (current.role()) {
            case SOLICITANTE -> requireRequester(ticket, actor.getId());
            case TECNICO -> {
                if (actor.getDepartment() == null
                        || !ticket.getCategory().getDepartment().getId().equals(actor.getDepartment().getId())) {
                    throw new AccessDeniedException("O chamado pertence a outro setor.");
                }
            }
            case ADMIN -> throw new AccessDeniedException("O perfil autenticado não tem acesso a esta operação.");
        }
        return new LockedTicket(ticket, actor);
    }

    public Users lockActor(AuthenticatedUser current) {
        return usersRepository.findByIdForUpdate(current.id())
                .filter(current::matches)
                .orElseThrow(() -> new CredentialsExpiredException("Autenticação revogada."));
    }

    public void requireRequester(Ticket ticket, Long requesterId) {
        if (!ticket.getRequester().getId().equals(requesterId)) {
            throw new AccessDeniedException("Apenas o solicitante dono pode acessar este chamado.");
        }
    }

    public void requireAssignedTechnician(Ticket ticket, Users technician) {
        if (ticket.getTechnician() == null || !ticket.getTechnician().getId().equals(technician.getId())) {
            throw new AccessDeniedException("Apenas o técnico responsável pode executar esta operação.");
        }
    }

    private ResourceNotFoundException missingTicket() {
        return new ResourceNotFoundException("Chamado não encontrado.");
    }

    public record LockedTicket(Ticket ticket, Users actor) {}
}
