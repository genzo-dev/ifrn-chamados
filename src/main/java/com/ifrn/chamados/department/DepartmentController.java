package com.ifrn.chamados.department;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ifrn.chamados.category.dto.CategoryResponseDTO;
import com.ifrn.chamados.department.dto.DepartmentRequestDTO;
import com.ifrn.chamados.department.dto.DepartmentResponseDTO;
import com.ifrn.chamados.department.dto.DepartmentUpdateDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/department")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentService departmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponseDTO create(@Valid @RequestBody DepartmentRequestDTO request) {
        return departmentService.create(request);
    }

    @GetMapping
    public Page<DepartmentResponseDTO> list(@RequestParam(required = false) String nome,
            @ParameterObject @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return departmentService.findAll(nome, pageable);
    }

    @GetMapping("/{id}")
    public DepartmentResponseDTO findById(@PathVariable Long id) {
        return departmentService.findById(id);
    }

    @GetMapping("/{id}/category")
    public List<CategoryResponseDTO> findCategoriesByDepartment(@PathVariable Long id) {
        return departmentService.findCategoriesByDepartment(id);
    }

    @PutMapping("/{id}")
    public DepartmentResponseDTO update(@PathVariable Long id, @Valid @RequestBody DepartmentUpdateDTO request) {
        return departmentService.updateById(id, request);
    }

    @DeleteMapping("/{id}")
    public DepartmentResponseDTO delete(@PathVariable Long id) {
        return departmentService.deleteById(id);
    }
}
