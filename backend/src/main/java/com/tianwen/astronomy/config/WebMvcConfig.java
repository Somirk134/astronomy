package com.tianwen.astronomy.config;

import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AppProperties appProperties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String prefix = appProperties.getUpload().getPublicPrefix();
        String baseDir = Path.of(appProperties.getUpload().getBaseDir()).toAbsolutePath().normalize().toString();
        registry.addResourceHandler(prefix + "/**")
                .addResourceLocations("file:" + baseDir + "/");
    }
}

