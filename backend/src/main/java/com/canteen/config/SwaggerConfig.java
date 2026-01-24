package com.canteen.config;

import io.swagger.annotations.ApiOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * Swagger配置类
 * 用于生成API文档
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .select()
                // 扫描带有@ApiOperation注解的方法
                .apis(RequestHandlerSelectors.withMethodAnnotation(ApiOperation.class))
                // 扫描controller包
                .apis(RequestHandlerSelectors.basePackage("com.canteen.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 构建API信息
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("校园智慧餐饮平台API文档")
                .description("校园智慧餐饮平台后端API接口文档")
                .version("1.0")
                .build();
    }
}
