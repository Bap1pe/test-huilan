package com.example.cruddemo3.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
  Knife4j / OpenAPI 文档配置：
  启动后访问 http://localhost:8082/doc.html 查看在线 API 文档。
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "Bearer Token";

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("cruddemo3 校园二手交易平台 API")
                        .description("后端开发考核（Java 方向：Spring Boot + MyBatis）。"
                                + "需鉴权接口请先调用 /api/v1/auth/login，再在右上角 Authorize 中填入返回的 Token。")
                        .version("1.0"))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("Authorization")
                                .description("值填 Bearer <token>，注意 Bearer 后有一个空格")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
    }
}
