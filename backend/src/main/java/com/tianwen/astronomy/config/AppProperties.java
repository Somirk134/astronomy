package com.tianwen.astronomy.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Upload upload = new Upload();
    private Cors cors = new Cors();

    @Data
    public static class Jwt {
        private String secret;
        private long expirationMinutes = 720;
    }

    @Data
    public static class Upload {
        private String baseDir = "uploads";
        private String publicPrefix = "/uploads";
        private List<String> allowedExtensions = new ArrayList<>();
    }

    @Data
    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>();
    }
}

