package com.cloudinfra.taskmanager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "deployment_tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "title is required")
    @Size(max = 120, message = "title must be 120 characters or fewer")
    @Column(nullable = false, length = 120)
    private String title;

    @NotBlank(message = "description is required")
    @Size(max = 1000, message = "description must be 1000 characters or fewer")
    @Column(nullable = false, length = 1000)
    private String description;

    @NotBlank(message = "environment is required")
    @Pattern(regexp = "dev|staging|production", message = "environment must be dev, staging, or production")
    @Column(nullable = false, length = 30)
    private String environment;

    @NotBlank(message = "status is required")
    @Pattern(regexp = "pending|in_progress|deployed|failed|rollback_required",
            message = "status must be pending, in_progress, deployed, failed, or rollback_required")
    @Column(nullable = false, length = 40)
    private String status;

    @NotBlank(message = "priority is required")
    @Pattern(regexp = "low|medium|high|critical", message = "priority must be low, medium, high, or critical")
    @Column(nullable = false, length = 20)
    private String priority;

    @NotBlank(message = "owner is required")
    @Size(max = 80, message = "owner must be 80 characters or fewer")
    @Column(nullable = false, length = 80)
    private String owner;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Task() {
    }

    public Task(String title, String description, String environment, String status, String priority, String owner) {
        this.title = title;
        this.description = description;
        this.environment = environment;
        this.status = status;
        this.priority = priority;
        this.owner = owner;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
