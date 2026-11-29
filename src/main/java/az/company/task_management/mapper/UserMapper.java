package az.company.task_management.mapper;

import az.company.task_management.dto.request.UserCreateRequest;
import az.company.task_management.dto.request.UserUpdateRequest;
import az.company.task_management.dto.response.UserResponse;
import az.company.task_management.dto.response.UserSummaryResponse;
import az.company.task_management.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class UserMapper {

    public UserEntity toEntity(UserCreateRequest request) {
        UserEntity entity = new UserEntity();

        entity.setUsername(request.username().toLowerCase().trim());
        entity.setPassword(request.password().trim());
        entity.setEmail(request.email().toLowerCase().trim());
        return entity;
    }

    public UserSummaryResponse toSummaryResponse(UserEntity entity) {
        return new UserSummaryResponse(
                entity.getId(),
                entity.getUsername()
        );
    }

    public UserResponse toResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getFirstName(),
                entity.getLastName()
        );
    }

    public void updateEntity(UserEntity entity, UserUpdateRequest request) {
        entity.setUsername(request.username().toLowerCase(Locale.ROOT).trim());
        entity.setEmail(request.email().toLowerCase(Locale.ROOT).trim());
        entity.setFirstName(request.firstName().trim());
        entity.setLastName(request.lastName().trim());
    }
}
