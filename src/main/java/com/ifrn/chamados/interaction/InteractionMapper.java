package com.ifrn.chamados.interaction;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.ifrn.chamados.interaction.dto.InteractionCreateDTO;
import com.ifrn.chamados.interaction.dto.InteractionResponseDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InteractionMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dateTime", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "ticket", ignore = true)
    Interaction toEntity(InteractionCreateDTO request);

    @Mapping(target = "authorId", source = "user.id")
    @Mapping(target = "authorName", source = "user.name")
    InteractionResponseDTO toResponse(Interaction interaction);

    List<InteractionResponseDTO> toResponses(List<Interaction> interactions);
}
