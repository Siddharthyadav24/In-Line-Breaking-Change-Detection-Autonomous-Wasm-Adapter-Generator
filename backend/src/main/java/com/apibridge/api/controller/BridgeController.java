package com.apibridge.api.controller;

import com.apibridge.api.dto.*;
import com.apibridge.api.service.UserBridgeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/bridge/v1/users")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
@Tag(name = "Legacy Compatibility Bridge", description = "Transforms legacy user requests into the current Users API")
public class BridgeController {
    private final UserBridgeService bridge;
    public BridgeController(UserBridgeService bridge) { this.bridge = bridge; }
    @Operation(summary = "Create a user through the legacy bridge")
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public UserResponse create(@Valid @RequestBody LegacyUserRequest request) { return bridge.create(request); }
}
