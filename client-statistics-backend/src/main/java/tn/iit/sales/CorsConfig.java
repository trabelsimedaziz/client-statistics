package tn.iit.sales;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Allows the React application, which runs on another port, to call this REST API. */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                        "http://localhost:5173",  // React with Vite
                        "http://localhost:3000",  // React with Create React App
                        "http://localhost:8091",  // main application of the class
                        "http://127.0.0.1:8091")
                .allowedMethods("GET");
    }
}
