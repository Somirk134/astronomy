package com.tianwen.astronomy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan("com.tianwen.astronomy.mapper")
public class AstronomyBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(AstronomyBackendApplication.class, args);
    }
}
