package com.apibridge.api.controller;

import com.apibridge.api.dto.TransformationEventResponse;
import com.apibridge.api.service.TransformationEventService;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/transformation-events")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
@Tag(name = "Transformation History")
public class TransformationHistoryController {
    private final TransformationEventService events;
    public TransformationHistoryController(TransformationEventService events) { this.events = events; }
    @Operation(summary = "List persisted bridge transformations")
    @GetMapping public List<TransformationEventResponse> list() { return events.recent(); }
}
