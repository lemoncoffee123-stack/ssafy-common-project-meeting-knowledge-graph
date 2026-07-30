package com.ssafy.projectree.domain.health.service;

import com.ssafy.projectree.domain.health.dto.response.HealthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final HealthEndpoint healthEndpoint;

    // 트랜잭션을 열지 않는다. DB가 죽은 상황에서 커넥션 획득 단계에서 먼저 터지면
    // 정작 알려야 할 DOWN 을 응답할 수 없다.
    public HealthResponse getHealth() {
        return HealthResponse.from(healthEndpoint.health());
    }
}
