package com.regulatrack.service;

import com.regulatrack.dto.UserCreateRequest;
import com.regulatrack.dto.UserResponse;
import com.regulatrack.dto.UserUpdateRequest;
import com.regulatrack.entity.User;
import com.regulatrack.exception.BadRequestException;
import com.regulatrack.exception.ResourceNotFoundException;
import com.regulatrack.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service managing user credentials, RBAC role assignment, and administrative account controls.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest request, String adminUsername) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered: " + request.getEmail());
        }

        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getEmail(),
                request.getRole()
        );

        User saved = userRepository.save(user);
        auditService.logAction(adminUsername, "CREATE_USER", "Created user: " + saved.getUsername() + " (" + saved.getRole() + ")");
        return new UserResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::new);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return new UserResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request, String adminUsername) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        user.setEnabled(request.isEnabled());

        User saved = userRepository.save(user);
        auditService.logAction(adminUsername, "UPDATE_USER", "Updated user: " + saved.getUsername() + " (Role: " + saved.getRole() + ", Enabled: " + saved.isEnabled() + ")");
        return new UserResponse(saved);
    }

    @Transactional
    public void deleteUser(Long id, String adminUsername) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new BadRequestException("Cannot delete default master administrator account");
        }

        userRepository.delete(user);
        auditService.logAction(adminUsername, "DELETE_USER", "Deleted user: " + user.getUsername());
    }
}
