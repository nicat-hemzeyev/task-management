package az.company.task_management.entity;

import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"createdBy", "assignee"})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Integer id;
    @Column(name = "title", length = 40, unique = true, nullable = false)
    String title;
    @Column(name = "description", columnDefinition = "TEXT", length = 2000)
    String description;
    @Column(name = "task_status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    TaskStatus taskStatus;
    @Column(name = "task_priority", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    TaskPriority taskPriority;
    @Column(name = "task_weight")
    Short taskWeight;
    @Column(name = "status", nullable = false)
    Boolean status;
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;
    @Column(name = "update_at", nullable = false)
    LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    UserEntity createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    UserEntity assignee;

    @PrePersist
    public void onCreate() {
        if (taskStatus == null) taskStatus = TaskStatus.TODO;
        if (status == null) status = true;
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}