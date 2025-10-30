package com.omnibus.presentation.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;


@Configuration
public class SwaggerConfig {

    @Bean
    OpenAPI openAPI(){
        return new OpenAPI()
            .servers(List.of(
                new Server().description("개발 서버").url("http://3.37.125.9:8088"),
                new Server().description("게이트웨이 서버").url("http://3.37.125.9:8808/main/")
                ))
            .info(info());
    }

    @Bean
    Info info(){
        return new Info()
            .title("OMNIBUS")
            .version("0.0.1")
            .description("omnibus 개발용 Swagger 입니다!")
            .description("개발 진행 상황이 실시간으로 적용됩니다");
    }
}
