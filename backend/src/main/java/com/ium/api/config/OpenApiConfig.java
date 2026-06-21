package com.ium.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI iumOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("i-um API")
                        .description("전시 관람 경험을 돕는 AI 도슨트 플랫폼 백엔드 API 문서입니다.")
                        .version("0.1.0"));
    }
}
