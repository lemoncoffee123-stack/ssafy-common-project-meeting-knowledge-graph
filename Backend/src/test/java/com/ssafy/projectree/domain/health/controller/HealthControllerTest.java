package com.ssafy.projectree.domain.health.controller;

import com.ssafy.projectree.ControllerTestSupport;
import com.ssafy.projectree.domain.health.dto.response.HealthResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HealthControllerTest extends ControllerTestSupport {

    @DisplayName("헬스 체크는 로그인 세션이 없어도 가능하다.")
    @Test
    void getHealth_withoutSession() throws Exception {
        // given
        given(healthService.getHealth()).willReturn(response());

        // when // then
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @DisplayName("매핑되지 않은 HTTP 메서드로 요청하면 405를 응답한다.")
    @Test
    void getHealth_withNotAllowedMethod() throws Exception {
        // when // then
        mockMvc.perform(post("/api/health"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.errorCode").value("METHOD_NOT_ALLOWED"));
    }

    @DisplayName("서비스에서 예기치 못한 예외가 발생하면 500과 INTERNAL_SERVER_ERROR를 응답한다.")
    @Test
    void getHealth_serviceThrows() throws Exception {
        // given
        given(healthService.getHealth())
                .willThrow(new RuntimeException("의도적으로 발생시킨 예외"));

        // when // then
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.errorCode").value("INTERNAL_SERVER_ERROR"));
    }

    private HealthResponse response() {
        return HealthResponse.builder()
                .status("UP")
                .components(Map.of("db", "UP"))
                .build();
    }
}
