package umonaz.omnibus.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server().description("본 서버").url("https://api.aunai.kr"),
                        new Server().description("로컬 서버").url("http://localhost:8808")))
                .info(info());
    }

    @Bean
    Info info() {
        return new Info().title("OMNIBUS").version("0.0.1").description("omnibus 개발용 Swagger 입니다!");
    }
}
