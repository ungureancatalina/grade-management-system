package ro.tpjad.grades.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Allows the React development server to call this service directly.
 *
 * <p>In the Docker setup every browser request goes through the gateway on port
 * 8080 and no cross origin call happens at all. During development, however,
 * Vite serves the UI from port 5173, so the browser needs this permission.</p>
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    /**
     * Reads the allowed origins from configuration.
     *
     * @param allowedOrigins comma separated list taken from {@code app.cors.allowed-origins}
     */
    public CorsConfig(@Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins.clone();
    }

    /**
     * Registers one permissive rule for the whole {@code /api} tree.
     *
     * @param registry registry handed over by Spring MVC
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
