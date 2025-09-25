package org.example;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {//添加跨域映射
        registry.addMapping("/**")//添加映射路径,允许所有请求,允许所有方法.
                .allowedOriginPatterns("*")//允许所有源
                .allowCredentials(true)//允许证书
                .allowedMethods("*")//允许的方法
                .allowedHeaders("*");//允许的头




    }
}
