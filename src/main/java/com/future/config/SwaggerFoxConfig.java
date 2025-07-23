package com.future.config;

;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2 // 开启 Swagger2 功能
public class SwaggerFoxConfig {

    /**
     * 配置 Swagger 文档信息
     */
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                // 扫描指定包下的接口（替换为你的控制器包路径）
                .apis(RequestHandlerSelectors.basePackage("com.future.controller"))
                .paths(PathSelectors.any()) // 匹配所有路径
                .build();
    }

    /**
     * 自定义 API 文档信息
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("SoulSprout API 文档") // 标题
                .description("SoulSprout 项目接口文档（基于 SwaggerFox）") // 描述
                .version("0.0.1-SNAPSHOT") // 版本
                .build();
    }
}