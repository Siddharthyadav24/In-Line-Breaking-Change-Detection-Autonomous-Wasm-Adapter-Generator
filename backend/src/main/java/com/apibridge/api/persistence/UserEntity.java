package com.apibridge.api.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id private String id;
    @Column(name = "display_name", nullable = false) private String displayName;
    @Column(nullable = false) private String age;
    @Column(nullable = false) private String status;
    @Column(nullable = false) private String email;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected UserEntity() {}
    public UserEntity(String id, String displayName, String age, String status, String email, Instant createdAt) {
        this.id = id; this.displayName = displayName; this.age = age; this.status = status; this.email = email; this.createdAt = createdAt;
    }
    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getAge() { return age; }
    public String getStatus() { return status; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
    public void update(String displayName, String age, String status, String email) { this.displayName = displayName; this.age = age; this.status = status; this.email = email; }
}
