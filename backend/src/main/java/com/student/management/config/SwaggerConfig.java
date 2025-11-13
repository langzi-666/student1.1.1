package com.student.management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2WebMvc;

/**
 * Swagger/Knife4j API文档配置类
 * 注意：@EnableSwagger2WebMvc 虽然标记为废弃，但在 Knife4j 3.0.3 版本中仍需要使用
 * 
 * @author Student Management System
 * @version 1.0
 */
@Configuration
@EnableSwagger2WebMvc
@SuppressWarnings("deprecation")
public class SwaggerConfig {

    /**
     * 创建API文档
     */
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                // 指定Controller扫描包路径
                .apis(RequestHandlerSelectors.basePackage("com.student.management.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 配置API文档的基本信息
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("学生管理系统API文档")
                .description("学生管理系统后端API接口文档，基于Knife4j构建")
                .version("1.0.0")
                .contact(new Contact("Student Management System", "", ""))
                .build();
    }
}
