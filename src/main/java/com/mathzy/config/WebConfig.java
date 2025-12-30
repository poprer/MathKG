package com.mathzy.config;

import com.mathzy.interceptors.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String path = Paths.get(System.getProperty("user.home"), "uploads").toUri().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(path);
    }

        @Override
        public void addCorsMappings(CorsRegistry registry) {
            // 允许所有路径
            registry.addMapping("/**")
                    // 允许的前端地址 (你的 Vue 地址)
                    // 如果为了方便，也可以写 "*" 允许所有，但写具体地址更规范
                    .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
                    // 允许的方法
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true);
        }
}
