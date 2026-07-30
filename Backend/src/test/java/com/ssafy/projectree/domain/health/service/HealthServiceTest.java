package com.ssafy.projectree.domain.health.service;

import com.ssafy.projectree.domain.health.dto.response.HealthResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.endpoint.SecurityContext;
import org.springframework.boot.health.actuate.endpoint.AdditionalHealthEndpointPath;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.actuate.endpoint.HealthEndpointGroup;
import org.springframework.boot.health.actuate.endpoint.HealthEndpointGroups;
import org.springframework.boot.health.actuate.endpoint.HttpCodeStatusMapper;
import org.springframework.boot.health.actuate.endpoint.StatusAggregator;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.health.registry.DefaultHealthContributorRegistry;
import org.springframework.boot.health.registry.DefaultReactiveHealthContributorRegistry;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

// HealthDescriptor 계층이 sealed 라 목을 만들 수 없다. 실제 HealthEndpoint 를 조립해서
// 액츄에이터의 집계 결과를 그대로 태운다.
class HealthServiceTest {

    @DisplayName("컴포넌트가 모두 UP 이면 집계 상태와 컴포넌트별 상태를 UP 으로 응답한다.")
    @Test
    void getHealth() {
        // given
        HealthService healthService = healthService(contributors(Health.up(), Health.up()));

        // when
        HealthResponse response = healthService.getHealth();

        // then
        assertThat(response.getStatus()).isEqualTo("UP");
        assertThat(response.getComponents())
                .containsExactly(entry("db", "UP"), entry("redis", "UP"));
    }

    @DisplayName("컴포넌트 하나가 DOWN 이면 집계 상태도 DOWN 으로 응답한다.")
    @Test
    void getHealth_withDownComponent() {
        // given
        HealthService healthService = healthService(
                contributors(Health.up(), Health.down(new RuntimeException("레디스 접속 실패"))));

        // when
        HealthResponse response = healthService.getHealth();

        // then
        assertThat(response.getStatus()).isEqualTo("DOWN");
        assertThat(response.getComponents())
                .containsExactly(entry("db", "UP"), entry("redis", "DOWN"));
    }

    @DisplayName("등록된 컴포넌트가 없으면 UP 과 빈 컴포넌트를 응답한다.")
    @Test
    void getHealth_withoutContributors() {
        // given
        HealthService healthService = healthService(Map.of());

        // when
        HealthResponse response = healthService.getHealth();

        // then
        assertThat(response.getStatus()).isEqualTo("UP");
        assertThat(response.getComponents()).isEmpty();
    }

    private Map<String, Health.Builder> contributors(Health.Builder db, Health.Builder redis) {
        Map<String, Health.Builder> contributors = new LinkedHashMap<>();
        contributors.put("db", db);
        contributors.put("redis", redis);

        return contributors;
    }

    private HealthService healthService(Map<String, Health.Builder> contributors) {
        DefaultHealthContributorRegistry registry = new DefaultHealthContributorRegistry();
        contributors.forEach((name, builder) -> {
            Health health = builder.build();
            registry.registerContributor(name, (HealthIndicator) () -> health);
        });

        HealthEndpoint healthEndpoint = new HealthEndpoint(
                registry,
                new DefaultReactiveHealthContributorRegistry(),
                HealthEndpointGroups.of(new TestHealthEndpointGroup(), Map.of()),
                null);

        return new HealthService(healthEndpoint);
    }

    private static class TestHealthEndpointGroup implements HealthEndpointGroup {

        @Override
        public boolean isMember(String name) {
            return true;
        }

        @Override
        public boolean showComponents(SecurityContext securityContext) {
            return true;
        }

        @Override
        public boolean showDetails(SecurityContext securityContext) {
            return true;
        }

        @Override
        public StatusAggregator getStatusAggregator() {
            return StatusAggregator.getDefault();
        }

        @Override
        public HttpCodeStatusMapper getHttpCodeStatusMapper() {
            return HttpCodeStatusMapper.getDefault();
        }

        @Override
        public AdditionalHealthEndpointPath getAdditionalPath() {
            return null;
        }
    }
}
