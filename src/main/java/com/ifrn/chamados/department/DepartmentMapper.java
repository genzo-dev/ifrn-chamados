package com.ifrn.chamados.department;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.ifrn.chamados.department.dto.DepartmentRequestDTO;
import com.ifrn.chamados.department.dto.DepartmentResponseDTO;
import com.ifrn.chamados.department.dto.DepartmentUpdateDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DepartmentMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "technicians", ignore = true)
    Department toEntity(DepartmentRequestDTO request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "technicians", ignore = true)
    void update(DepartmentUpdateDTO request, @MappingTarget Department department);

    DepartmentResponseDTO toResponse(Department department);
}
