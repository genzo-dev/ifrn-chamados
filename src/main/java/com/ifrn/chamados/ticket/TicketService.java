package com.ifrn.chamados.ticket;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifrn.chamados.auth.AuthenticatedUser;
import com.ifrn.chamados.category.Category;
import com.ifrn.chamados.category.CategoryRepository;
import com.ifrn.chamados.common.enums.Priority;
import com.ifrn.chamados.common.enums.Status;
import com.ifrn.chamados.common.enums.UserType;
import com.ifrn.chamados.common.exception.InvalidStateException;
import com.ifrn.chamados.common.utils.EntityFinder;
import com.ifrn.chamados.interaction.InteractionRepository;
import com.ifrn.chamados.ticket.dto.TicketCreateDTO;
import com.ifrn.chamados.ticket.dto.TicketDetailResponseDTO;
import com.ifrn.chamados.ticket.dto.TicketResolveDTO;
import com.ifrn.chamados.ticket.dto.TicketResponseDTO;
import com.ifrn.chamados.users.Users;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketService {
    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final InteractionRepository interactionRepository;
    private final TicketMapper ticketMapper;
    private final TicketAccess ticketAccess;

    @PreAuthorize("hasRole('SOLICITANTE')")
    @Transactional
    public TicketResponseDTO create(TicketCreateDTO request) {
        Users requester = ticketAccess.lockActor(AuthenticatedUser.current());
        Category category = EntityFinder.findByIdOrThrow(categoryRepository, request.categoryId(), "Categoria");
        Ticket ticket = ticketMapper.toEntity(request);
        ticket.setRequester(requester);
        ticket.setCategory(category);
        ticket.setStatus(Status.ABERTO);
        ticket.setOpeningDate(LocalDateTime.now());
        if (ticket.getPriority() == null) {
            ticket.setPriority(Priority.MEDIA);
        }
        return ticketMapper.toResponse(ticketRepository.save(ticket));
    }

    public Page<TicketResponseDTO> findAllFiltered(Status status, Priority priority, Long departmentId, Long categoryId,
            Long requesterId, Long technicianId, LocalDateTime start, LocalDateTime end, Pageable pageable) {
        AuthenticatedUser actor = AuthenticatedUser.current();
        Long allowedRequester = actor.role() == UserType.SOLICITANTE ? actor.id() : null;
        Long allowedDepartment = actor.role() == UserType.TECNICO ? actor.departmentId() : null;
        if (actor.role() == UserType.TECNICO && allowedDepartment == null) {
            throw new AccessDeniedException("O técnico precisa estar vinculado a um setor.");
        }

        return ticketRepository.findWithFilters(status, priority, departmentId, categoryId, requesterId, technicianId,
                allowedRequester, allowedDepartment, start, end, pageable).map(ticketMapper::toResponse);
    }

    @PreAuthorize("hasRole('SOLICITANTE')")
    public TicketDetailResponseDTO findById(Long id) {
        Ticket ticket = EntityFinder.findByIdOrThrow(ticketRepository, id, "Chamado");
        ticketAccess.requireRequester(ticket, AuthenticatedUser.current().id());
        return ticketMapper.toDetail(ticket, interactionRepository.findByTicketIdOrderByDateTimeAscIdAsc(id));
    }

    @PreAuthorize("hasRole('TECNICO')")
    @Transactional
    public TicketResponseDTO assignTicket(Long id) {
        TicketAccess.LockedTicket access = ticketAccess.lockForMutation(id);
        Ticket ticket = access.ticket();
        if (ticket.getStatus() != Status.ABERTO) {
            throw new InvalidStateException("Apenas chamados ABERTO podem ser assumidos.");
        }
        ticket.setTechnician(access.actor());
        ticket.setStatus(Status.EM_ATENDIMENTO);
        return ticketMapper.toResponse(ticket);
    }

    @PreAuthorize("hasRole('TECNICO')")
    @Transactional
    public TicketResponseDTO resolveTicket(Long id, TicketResolveDTO request) {
        TicketAccess.LockedTicket access = ticketAccess.lockForMutation(id);
        Ticket ticket = access.ticket();
        if (ticket.getStatus() != Status.EM_ATENDIMENTO) {
            throw new InvalidStateException("Apenas chamados EM_ATENDIMENTO podem ser resolvidos.");
        }
        ticketAccess.requireAssignedTechnician(ticket, access.actor());
        ticket.setSolution(request.solution());
        ticket.setClosingDate(LocalDateTime.now());
        ticket.setStatus(Status.RESOLVIDO);
        return ticketMapper.toResponse(ticket);
    }

    @PreAuthorize("hasRole('SOLICITANTE')")
    @Transactional
    public TicketResponseDTO cancelTicket(Long id) {
        Ticket ticket = ticketAccess.lockForMutation(id).ticket();
        if (ticket.getStatus() != Status.ABERTO) {
            throw new InvalidStateException("Apenas chamados ABERTO podem ser cancelados.");
        }
        ticket.setStatus(Status.CANCELADO);
        return ticketMapper.toResponse(ticket);
    }
}
