package com.apibridge.api.service;

import com.apibridge.api.dto.UserRequest;
import com.apibridge.api.persistence.UserEntity;
import com.apibridge.api.persistence.UserJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserJpaRepository users;
    public UserService(UserJpaRepository users) { this.users = users; }
    @Transactional public UserEntity create(UserRequest request) { return users.save(new UserEntity(UUID.randomUUID().toString(), request.displayName(), request.age(), request.status(), request.email(), Instant.now())); }
    @Transactional(readOnly = true) public List<UserEntity> list() { return users.findAll(); }
    @Transactional(readOnly = true) public UserEntity get(String id) { return users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found: " + id)); }
    @Transactional public UserEntity update(String id, UserRequest request) { var user = get(id); user.update(request.displayName(), request.age(), request.status(), request.email()); return users.save(user); }
    @Transactional public void delete(String id) { users.delete(get(id)); }
}
