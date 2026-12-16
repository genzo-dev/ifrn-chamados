package com.ifrn.chamados.category;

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

import com.ifrn.chamados.category.dto.CategoryCreateDTO;
import com.ifrn.chamados.category.dto.CategoryResponseDTO;
import com.ifrn.chamados.category.dto.CategoryUpdateDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponseDTO create(@Valid @RequestBody CategoryCreateDTO request) {
        return categoryService.create(request);
    }

    @GetMapping
    public Page<CategoryResponseDTO> list(@RequestParam(required = false) String name,
            @RequestParam(required = false) Long departmentId,
            @ParameterObject @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return categoryService.findAllFiltered(name, departmentId, pageable);
    }

    @GetMapping("/{id}")
    public CategoryResponseDTO findById(@PathVariable Long id) {
        return categoryService.findById(id);
    }

    @PutMapping("/{id}")
    public CategoryResponseDTO update(@PathVariable Long id, @Valid @RequestBody CategoryUpdateDTO request) {
        return categoryService.updateById(id, request);
    }

    @DeleteMapping("/{id}")
    public CategoryResponseDTO delete(@PathVariable Long id) {
        return categoryService.deleteById(id);
    }
}
