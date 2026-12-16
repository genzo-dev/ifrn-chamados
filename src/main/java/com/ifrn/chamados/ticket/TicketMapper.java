package com.ifrn.chamados.ticket;

import java.util.List;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.ifrn.chamados.interaction.Interaction;
import com.ifrn.chamados.interaction.InteractionMapper;
import com.ifrn.chamados.ticket.dto.TicketCreateDTO;
import com.ifrn.chamados.ticket.dto.TicketDetailResponseDTO;
import com.ifrn.chamados.ticket.dto.TicketResponseDTO;

@Mapper(componentModel = "spring", uses = InteractionMapper.class, injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TicketMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "openingDate", ignore = true)
    @Mapping(target = "closingDate", ignore = true)
    @Mapping(target = "solution", ignore = true)
    @Mapping(target = "requester", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "technician", ignore = true)
    Ticket toEntity(TicketCreateDTO request);

    @Mapping(target = "requesterId", source = "requester.id")
    @Mapping(target = "requesterName", source = "requester.name")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "technicianId", source = "technician.id")
    @Mapping(target = "technicianName", source = "technician.name")
    TicketResponseDTO toResponse(Ticket ticket);

    @Mapping(target = "requesterId", source = "ticket.requester.id")
    @Mapping(target = "requesterName", source = "ticket.requester.name")
    @Mapping(target = "categoryId", source = "ticket.category.id")
    @Mapping(target = "categoryName", source = "ticket.category.name")
    @Mapping(target = "technicianId", source = "ticket.technician.id")
    @Mapping(target = "technicianName", source = "ticket.technician.name")
    @Mapping(target = "interactions", source = "interactions")
    TicketDetailResponseDTO toDetail(Ticket ticket, List<Interaction> interactions);
}
