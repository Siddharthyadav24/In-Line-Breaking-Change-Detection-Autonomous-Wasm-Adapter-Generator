package com.apibridge.api.controller;

import com.apibridge.api.dto.*;
import com.apibridge.api.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v2/users")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
@Tag(name = "Current Users API", description = "Production-style persisted users")
public class UserController {
    private final UserService users;
    public UserController(UserService users) { this.users = users; }
    @Operation(summary = "Create a user") @PostMapping @ResponseStatus(HttpStatus.CREATED) public UserResponse create(@Valid @RequestBody UserRequest request) { return UserResponse.from(users.create(request)); }
    @Operation(summary = "List stored users") @GetMapping public List<UserResponse> list() { return users.list().stream().map(UserResponse::from).toList(); }
    @Operation(summary = "Get a user") @GetMapping("/{id}") public UserResponse get(@PathVariable String id) { return UserResponse.from(users.get(id)); }
    @Operation(summary = "Replace a user") @PutMapping("/{id}") public UserResponse update(@PathVariable String id, @Valid @RequestBody UserRequest request) { return UserResponse.from(users.update(id, request)); }
    @Operation(summary = "Delete a user") @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id) { users.delete(id); }
}
