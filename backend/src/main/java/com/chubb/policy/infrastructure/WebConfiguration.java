package com.chubb.policy.infrastructure;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class WebConfiguration implements WebMvcConfigurer {
 @Override public void addCorsMappings(CorsRegistry registry){registry.addMapping("/api/**").allowedOrigins("http://localhost:4200").allowedMethods("GET","PATCH","OPTIONS").allowedHeaders("*");}
}
