package com.ifrn.chamados.users;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifrn.chamados.auth.AccountDetailsService;
import com.ifrn.chamados.auth.Passwords;
import com.ifrn.chamados.auth.dto.RegisterRequest;
import com.ifrn.chamados.common.enums.Status;
import com.ifrn.chamados.common.enums.UserType;
import com.ifrn.chamados.common.exception.DuplicateResourceException;
import com.ifrn.chamados.common.exception.ResourceNotFoundException;
import com.ifrn.chamados.common.utils.EntityFinder;
import com.ifrn.chamados.department.Department;
import com.ifrn.chamados.department.DepartmentRepository;
import com.ifrn.chamados.ticket.Ticket;
import com.ifrn.chamados.ticket.TicketRepository;
import com.ifrn.chamados.users.dto.UserCreateDTO;
import com.ifrn.chamados.users.dto.UserResponseDTO;
import com.ifrn.chamados.users.dto.UserUpdateDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsersService {
    private final UsersRepository usersRepository;
    private final DepartmentRepository departmentRepository;
    private final TicketRepository ticketRepository;
    private final UserMapper userMapper;
    private final Passwords passwords;

    @Transactional
    public UserResponseDTO register(RegisterRequest request) {
        Users user = userMapper.toEntity(request);
        user.setUserType(UserType.SOLICITANTE);
        return create(user, request.email(), request.password());
    }

    @Transactional
    public UserResponseDTO createTechnician(UserCreateDTO request) {
        Users user = userMapper.toEntity(request);
        user.setUserType(UserType.TECNICO);
        user.setDepartment(EntityFinder.findByIdOrThrow(departmentRepository, request.departmentId(), "Setor"));
        return create(user, request.email(), request.password());
    }

    private UserResponseDTO create(Users user, String email, String password) {
        String normalized = AccountDetailsService.normalizeEmail(email);
        if (usersRepository.existsByEmail(normalized)) {
            throw new DuplicateResourceException("O e-mail informado já está sendo utilizado.");
        }
        if (usersRepository.existsByRegistrationNumber(user.getRegistrationNumber())) {
            throw new DuplicateResourceException("A matrícula já está cadastrada no sistema.");
        }
        user.setEmail(normalized);
        user.setPassword(passwords.hash(password));
        return userMapper.toResponse(usersRepository.save(user));
    }

    public Page<UserResponseDTO> listTechnicians(String name, Long departmentId, Pageable pageable) {
        String searchName = (name == null || name.isBlank()) ? null : name.strip();
        return usersRepository.findWithFilters(searchName, UserType.TECNICO, departmentId, pageable)
                .map(userMapper::toResponse);
    }

    public UserResponseDTO findTechnician(Long id) {
        Users user = usersRepository.findByIdAndUserType(id, UserType.TECNICO)
                .orElseThrow(() -> new ResourceNotFoundException("Técnico não encontrado."));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponseDTO updateTechnician(Long id, UserUpdateDTO request) {
        Users user = lockTechnician(id);
        if (request.departmentId() != null
                && (user.getDepartment() == null || !request.departmentId().equals(user.getDepartment().getId()))) {
            Department department = EntityFinder.findByIdOrThrow(departmentRepository, request.departmentId(), "Setor");
            returnAssignedTicketsToQueue(id);
            user.setDepartment(department);
        }

        String email = request.email() == null ? user.getEmail() : AccountDetailsService.normalizeEmail(request.email());
        boolean emailChanged = !email.equals(user.getEmail());
        if (emailChanged && usersRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException("O e-mail informado já está sendo utilizado.");
        }
        if (request.password() != null) {
            user.setPassword(passwords.hash(request.password()));
        }
        if (emailChanged || request.password() != null) {
            user.setEmail(email);
            user.setCredentialVersion(user.getCredentialVersion() + 1);
        }
        userMapper.update(request, user);
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponseDTO deactivateTechnician(Long id) {
        Users user = lockTechnician(id);
        if (user.isActive()) {
            returnAssignedTicketsToQueue(id);
            user.setActive(false);
            user.setCredentialVersion(user.getCredentialVersion() + 1);
        }
        return userMapper.toResponse(user);
    }

    private Users lockTechnician(Long id) {
        return usersRepository.findByIdForUpdate(id)
                .filter(user -> user.getUserType() == UserType.TECNICO)
                .orElseThrow(() -> new ResourceNotFoundException("Técnico não encontrado."));
    }

    private void returnAssignedTicketsToQueue(Long technicianId) {
        ticketRepository.findByTechnicianIdAndStatusOrderById(technicianId, Status.EM_ATENDIMENTO)
                .forEach(Ticket::returnToQueue);
    }
}
