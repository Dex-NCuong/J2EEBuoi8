package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Lay duong dan tuyet doi den thu muc static/images
        String uploadPath = Paths.get("src/main/resources/static/images")
                .toAbsolutePath().toUri().toString();

        // Map URL /images/** -> thu muc tren dia cung
        registry.addResourceHandler("/images/**")
                .addResourceLocations(uploadPath + "/");
    }
}
