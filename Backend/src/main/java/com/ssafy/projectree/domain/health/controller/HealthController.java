package com.ssafy.projectree.domain.health.controller;

import com.ssafy.projectree.domain.health.dto.response.HealthResponse;
import com.ssafy.projectree.domain.health.service.HealthService;
import com.ssafy.projectree.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "health")
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @GetMapping
    public ResponseEntity<ApiResponse<HealthResponse>> getHealth() {
        return ResponseEntity.ok(ApiResponse.success(healthService.getHealth()));
    }
}
