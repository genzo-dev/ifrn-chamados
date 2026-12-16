package com.ifrn.chamados.department;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifrn.chamados.category.CategoryMapper;
import com.ifrn.chamados.category.CategoryRepository;
import com.ifrn.chamados.category.dto.CategoryResponseDTO;
import com.ifrn.chamados.common.exception.DuplicateResourceException;
import com.ifrn.chamados.common.exception.ResourceInUseException;
import com.ifrn.chamados.common.utils.EntityFinder;
import com.ifrn.chamados.department.dto.DepartmentRequestDTO;
import com.ifrn.chamados.department.dto.DepartmentResponseDTO;
import com.ifrn.chamados.department.dto.DepartmentUpdateDTO;
import com.ifrn.chamados.ticket.TicketRepository;
import com.ifrn.chamados.users.UsersRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final UsersRepository usersRepository;
    private final DepartmentMapper departmentMapper;
    private final CategoryMapper categoryMapper;

    @Transactional
    public DepartmentResponseDTO create(DepartmentRequestDTO request) {
        verifyUnique(request.name(), request.abbreviation(), null);
        Department department = departmentMapper.toEntity(request);
        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    public Page<DepartmentResponseDTO> findAll(String name, Pageable pageable) {
        Page<Department> departments = (name == null || name.isBlank())
                ? departmentRepository.findAll(pageable)
                : departmentRepository.findByNameContainingIgnoreCase(name, pageable);
        return departments.map(departmentMapper::toResponse);
    }

    public DepartmentResponseDTO findById(Long id) {
        return departmentMapper.toResponse(getDepartment(id));
    }

    @Transactional
    public DepartmentResponseDTO updateById(Long id, DepartmentUpdateDTO request) {
        Department department = getDepartment(id);
        verifyUnique(request.name(), request.abbreviation(), id);
        departmentMapper.update(request, department);
        return departmentMapper.toResponse(department);
    }

    @Transactional
    public DepartmentResponseDTO deleteById(Long id) {
        Department department = getDepartment(id);
        if (ticketRepository.existsByCategoryDepartmentId(id)) {
            throw new ResourceInUseException("Não é possível excluir um setor que possui chamados vinculados.");
        }
        if (categoryRepository.existsByDepartmentId(id)) {
            throw new ResourceInUseException("Não é possível excluir um setor que possui categorias vinculadas.");
        }
        if (usersRepository.existsByDepartmentId(id)) {
            throw new ResourceInUseException("Não é possível excluir um setor que possui usuários vinculados.");
        }
        DepartmentResponseDTO response = departmentMapper.toResponse(department);
        departmentRepository.delete(department);
        return response;
    }

    public List<CategoryResponseDTO> findCategoriesByDepartment(Long id) {
        return categoryMapper.toResponses(getDepartment(id).getCategories());
    }

    private Department getDepartment(Long id) {
        return EntityFinder.findByIdOrThrow(departmentRepository, id, "Setor");
    }

    private void verifyUnique(String name, String abbreviation, Long id) {
        boolean nameTaken = id == null ? departmentRepository.existsByNameIgnoreCase(name)
                : departmentRepository.existsByNameIgnoreCaseAndIdNot(name, id);
        if (nameTaken) {
            throw new DuplicateResourceException("Já existe um departamento com esse nome.");
        }
        boolean abbreviationTaken = id == null ? departmentRepository.existsByAbbreviationIgnoreCase(abbreviation)
                : departmentRepository.existsByAbbreviationIgnoreCaseAndIdNot(abbreviation, id);
        if (abbreviationTaken) {
            throw new DuplicateResourceException("Já existe um departamento com essa sigla.");
        }
    }
}
