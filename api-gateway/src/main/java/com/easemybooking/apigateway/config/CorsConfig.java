package com.easemybooking.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * None of the 5 backend services configure CORS -- a browser frontend
 * calling them directly gets blocked by the browser itself before the
 * request even reaches Spring Security. Handling it once here, at the
 * single public entry point, means the 5 services stay exactly as they
 * are; this is new behavior added at the edge, not a change to any
 * existing service.
 *
 * Allowed origins come from the cors.allowed-origins property
 * (application.properties) -- add your deployed frontend's URL there
 * alongside the local dev ports already listed.
 */
@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        // Frontend sends the JWT as "Authorization: Bearer ..." rather than
        // a cookie, so credentials aren't strictly required -- left on so
        // a cookie-based frontend (or one reading a Set-Cookie somewhere)
        // isn't blocked by a default you'd otherwise have to discover later.
        config.setAllowCredentials(true);

        source.registerCorsConfiguration("/**", config);

        // Highest precedence: CORS preflight (OPTIONS) requests need to be
        // answered before routing even runs.
        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        bean.setOrder(Integer.MIN_VALUE);
        return bean;
    }
}
