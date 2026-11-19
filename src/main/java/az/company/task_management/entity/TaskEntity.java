package az.company.task_management.entity;

import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TaskEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @Column(name = "title", length = 30,unique = true,nullable = false)
    String title;

    @Column(name = "description", columnDefinition = "TEXT")
    String description;

    @Column(name = "task_status")
    @Enumerated(EnumType.STRING)
    TaskStatus taskStatus = TaskStatus.TODO;

    @Column(name = "task_priority")
    @Enumerated(EnumType.STRING)
    TaskPriority taskPriority;

    @Column(name = "task_weight")
    String taskWeight;

    @Column(name = "status")
    Boolean status = true;

    @Column(name = "created_at")
    LocalDateTime createdAt = LocalDateTime.now();
}
