package com.ssafy.projectree.domain.health.dto.response;

import lombok.Builder;
import lombok.Getter;
import org.springframework.boot.health.actuate.endpoint.CompositeHealthDescriptor;
import org.springframework.boot.health.actuate.endpoint.HealthDescriptor;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
public class HealthResponse {

    private final String status;
    private final Map<String, String> components;

    @Builder
    private HealthResponse(String status, Map<String, String> components) {
        this.status = status;
        this.components = components;
    }

    public static HealthResponse from(HealthDescriptor descriptor) {
        return new HealthResponse(descriptor.getStatus().getCode(), componentsOf(descriptor));
    }

    // 컴포넌트별 상태는 Composite 서술자에만 있다. HealthDescriptor 는 getStatus() 만
    // 보장하므로 좁히지 못하면 집계 상태만 응답한다.
    private static Map<String, String> componentsOf(HealthDescriptor descriptor) {
        if (!(descriptor instanceof CompositeHealthDescriptor composite)) {
            return Map.of();
        }

        Map<String, String> components = new LinkedHashMap<>();
        composite.getComponents()
                .forEach((name, component) -> components.put(name, component.getStatus().getCode()));

        return components;
    }
}
