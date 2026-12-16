package com.ifrn.chamados.category;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.ifrn.chamados.category.dto.CategoryCreateDTO;
import com.ifrn.chamados.category.dto.CategoryResponseDTO;
import com.ifrn.chamados.category.dto.CategoryUpdateDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CategoryMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", ignore = true)
    Category toEntity(CategoryCreateDTO request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", ignore = true)
    void update(CategoryUpdateDTO request, @MappingTarget Category category);

    @Mapping(target = "department_id", source = "department.id")
    CategoryResponseDTO toResponse(Category category);

    List<CategoryResponseDTO> toResponses(List<Category> categories);
}
