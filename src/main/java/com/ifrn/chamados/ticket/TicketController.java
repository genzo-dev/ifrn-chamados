package com.ifrn.chamados.ticket;

import java.time.LocalDateTime;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ifrn.chamados.common.enums.Priority;
import com.ifrn.chamados.common.enums.Status;
import com.ifrn.chamados.ticket.dto.TicketCreateDTO;
import com.ifrn.chamados.ticket.dto.TicketDetailResponseDTO;
import com.ifrn.chamados.ticket.dto.TicketResolveDTO;
import com.ifrn.chamados.ticket.dto.TicketResponseDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ticket")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponseDTO create(@Valid @RequestBody TicketCreateDTO request) {
        return ticketService.create(request);
    }

    @GetMapping
    public Page<TicketResponseDTO> list(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false, name = "setorId") Long departmentId,
            @RequestParam(required = false, name = "categoriaId") Long categoryId,
            @RequestParam(required = false, name = "solicitanteId") Long requesterId,
            @RequestParam(required = false, name = "tecnicoId") Long technicianId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @ParameterObject
            @PageableDefault(size = 10, sort = "openingDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ticketService.findAllFiltered(status, priority, departmentId, categoryId, requesterId, technicianId,
                dataInicio, dataFim, pageable);
    }

    @GetMapping("/{id}")
    public TicketDetailResponseDTO findById(@PathVariable Long id) {
        return ticketService.findById(id);
    }

    @PatchMapping("/{id}/assign")
    public TicketResponseDTO assignTicket(@PathVariable Long id) {
        return ticketService.assignTicket(id);
    }

    @PatchMapping("/{id}/resolve")
    public TicketResponseDTO resolveTicket(@PathVariable Long id, @Valid @RequestBody TicketResolveDTO request) {
        return ticketService.resolveTicket(id, request);
    }

    @PatchMapping("/{id}/cancel")
    public TicketResponseDTO cancelTicket(@PathVariable Long id) {
        return ticketService.cancelTicket(id);
    }
}
