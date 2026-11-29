package az.company.task_management.dto.response;

import java.util.List;

public record UserPageResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean hasNext

) {
}
