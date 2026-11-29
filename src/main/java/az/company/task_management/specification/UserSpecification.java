package az.company.task_management.specification;

import az.company.task_management.entity.UserEntity;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {
    private UserSpecification() {
    }

    public static Specification<UserEntity> isActive() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isTrue(root.get("isEnabled"));

    }
}
