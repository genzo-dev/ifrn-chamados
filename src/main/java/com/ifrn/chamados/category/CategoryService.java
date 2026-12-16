package com.ifrn.chamados.category;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifrn.chamados.category.dto.CategoryCreateDTO;
import com.ifrn.chamados.category.dto.CategoryResponseDTO;
import com.ifrn.chamados.category.dto.CategoryUpdateDTO;
import com.ifrn.chamados.common.enums.Status;
import com.ifrn.chamados.common.exception.DuplicateResourceException;
import com.ifrn.chamados.common.exception.ResourceInUseException;
import com.ifrn.chamados.common.exception.ResourceNotFoundException;
import com.ifrn.chamados.common.utils.EntityFinder;
import com.ifrn.chamados.department.Department;
import com.ifrn.chamados.department.DepartmentRepository;
import com.ifrn.chamados.ticket.Ticket;
import com.ifrn.chamados.ticket.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final DepartmentRepository departmentRepository;
    private final TicketRepository ticketRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryResponseDTO create(CategoryCreateDTO request) {
        verifyUnique(request.name(), request.description(), null);
        Department department = EntityFinder.findByIdOrThrow(departmentRepository, request.department_id(), "Setor");
        Category category = categoryMapper.toEntity(request);
        category.setDepartment(department);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    public Page<CategoryResponseDTO> findAllFiltered(String name, Long departmentId, Pageable pageable) {
        return categoryRepository.findWithFilters(name, departmentId, pageable).map(categoryMapper::toResponse);
    }

    public CategoryResponseDTO findById(Long id) {
        return categoryMapper.toResponse(EntityFinder.findByIdOrThrow(categoryRepository, id, "Categoria"));
    }

    @Transactional
    public CategoryResponseDTO updateById(Long id, CategoryUpdateDTO request) {
        Category category = categoryRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada."));
        verifyUnique(request.name(), request.description(), id);
        if (!request.departmentId().equals(category.getDepartment().getId())) {
            Department department = EntityFinder.findByIdOrThrow(departmentRepository, request.departmentId(), "Setor");
            ticketRepository.findByCategoryIdAndStatusOrderById(id, Status.EM_ATENDIMENTO)
                    .forEach(Ticket::returnToQueue);
            category.setDepartment(department);
        }
        categoryMapper.update(request, category);
        return categoryMapper.toResponse(category);
    }

    @Transactional
    public CategoryResponseDTO deleteById(Long id) {
        Category category = EntityFinder.findByIdOrThrow(categoryRepository, id, "Categoria");
        if (ticketRepository.existsByCategoryId(id)) {
            throw new ResourceInUseException("Não é possível excluir uma categoria que possui chamados vinculados.");
        }
        CategoryResponseDTO response = categoryMapper.toResponse(category);
        categoryRepository.delete(category);
        return response;
    }

    private void verifyUnique(String name, String description, Long id) {
        boolean nameTaken = id == null ? categoryRepository.existsByNameIgnoreCase(name)
                : categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id);
        if (nameTaken) {
            throw new DuplicateResourceException("Já existe uma categoria com esse nome.");
        }
        boolean descriptionTaken = id == null ? categoryRepository.existsByDescriptionIgnoreCase(description)
                : categoryRepository.existsByDescriptionIgnoreCaseAndIdNot(description, id);
        if (descriptionTaken) {
            throw new DuplicateResourceException("Já existe uma categoria com a mesma descrição.");
        }
    }
}
