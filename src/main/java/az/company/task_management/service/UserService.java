package az.company.task_management.service;

import az.company.task_management.dto.request.UserChangePasswordRequest;
import az.company.task_management.dto.request.UserCreateRequest;
import az.company.task_management.dto.request.UserUpdateRequest;
import az.company.task_management.dto.response.UserPageResponse;
import az.company.task_management.dto.response.UserResponse;
import az.company.task_management.dto.response.UserSummaryResponse;
import az.company.task_management.entity.UserEntity;
import az.company.task_management.exception.user.*;
import az.company.task_management.mapper.UserMapper;
import az.company.task_management.repository.UserRepository;
import az.company.task_management.specification.UserSpecification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Slf4j
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository repository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, UserMapper mapper, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void saveUser(UserCreateRequest request) {
        String username = request.username().toLowerCase(Locale.ROOT).trim();
        String email = request.email().toLowerCase(Locale.ROOT).trim();
        log.debug("User saving, username={}", username);
        if (repository.existsByUsername(username)) {
            log.warn("username already exists username={}", username);
            throw new UserAlreadyExistsException("Username already exists");
        }
        if (repository.existsByEmail(email)) {
            log.warn("Email already exists email={}", email);
            throw new UserAlreadyExistsException("Email already exists");
        }
        UserEntity entity = mapper.toEntity(request);
        entity.setPassword(passwordEncoder.encode(request.password()));
        repository.save(entity);
        log.info("User created, id={}", entity.getId());
    }

    public UserResponse getById(Integer id) {
        UserEntity entity = getEntityById(id);
        return mapper.toResponse(entity);
    }

    public UserPageResponse<UserSummaryResponse> getAll(int pageNumber, int pageSize) {

        Pageable pageable = PageRequest.of(pageNumber, pageSize);

        Specification<UserEntity> specification = Specification.allOf(
                UserSpecification.isActive()
        );
        Page<UserEntity> page = repository.findAll(specification, pageable);
        List<UserSummaryResponse> elements = page.getContent()
                .stream()
                .map(mapper::toSummaryResponse)
                .toList();

        return new UserPageResponse<>(
                elements,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext()
        );
    }

    @Transactional
    public void updateUser(Integer id, UserUpdateRequest request) {
        log.debug("User updating, id={}", id);
        UserEntity entity = getEntityById(id);

        mapper.updateEntity(entity, request);
        repository.save(entity);
        log.info("User updated id={}", id);
    }

    @Transactional
    public void changePassword(Integer id, UserChangePasswordRequest request) {
        UserEntity entity = getEntityById(id);
        if (!passwordEncoder.matches(request.oldPassword(), entity.getPassword()))
            throw new InvalidChangePasswordException("old password is incorrect");
        if (passwordEncoder.matches(request.newPassword(), entity.getPassword()))
            throw new InvalidChangePasswordException("new password must differ from old password");
        if (!passwordEncoder.matches(request.newPassword(), request.confirmPassword()))
            throw new InvalidChangePasswordException("passwords do not match");

        entity.setPassword(passwordEncoder.encode(request.newPassword()));
        repository.save(entity);

    }

    @Transactional
    public void deleteUser(Integer id) {
        UserEntity entity = getEntityById(id);
        if (!entity.isEnabled()) {
            throw new UserAlreadyDeletedException("user already delete");
        }
        entity.setEnabled(false);
        repository.save(entity);


    }

    @Transactional
    public void activateUser(Integer id) {
        UserEntity entity = getEntityById(id);
        if (entity.isEnabled()) {
            log.warn("User already activate, id={}", id);
            throw new UserAlreadyActivateException("user already activate");
        }
        entity.setEnabled(true);
        repository.save(entity);

    }

    protected UserEntity getEntityById(Integer id) {
        return repository.findByIdAndIsEnabledIsTrue(id)
                .orElseThrow(() -> {
                    log.warn("User not found, id={}", id);
                    return new UserNotFoundException(id);
                });
    }

}
