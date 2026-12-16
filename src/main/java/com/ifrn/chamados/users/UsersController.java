package com.ifrn.chamados.users;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ifrn.chamados.users.dto.UserCreateDTO;
import com.ifrn.chamados.users.dto.UserResponseDTO;
import com.ifrn.chamados.users.dto.UserUpdateDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UsersController {
    private final UsersService usersService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO create(@Valid @RequestBody UserCreateDTO request) {
        return usersService.createTechnician(request);
    }

    @GetMapping
    public Page<UserResponseDTO> list(@RequestParam(required = false) String name,
            @RequestParam(required = false) Long departmentId,
            @ParameterObject @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return usersService.listTechnicians(name, departmentId, pageable);
    }

    @GetMapping("/{id}")
    public UserResponseDTO findById(@PathVariable Long id) {
        return usersService.findTechnician(id);
    }

    @PutMapping("/{id}")
    public UserResponseDTO update(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO request) {
        return usersService.updateTechnician(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    public UserResponseDTO deactivate(@PathVariable Long id) {
        return usersService.deactivateTechnician(id);
    }
}
