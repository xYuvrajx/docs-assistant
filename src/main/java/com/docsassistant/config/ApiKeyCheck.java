package com.docsassistant.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// runs before the request body is read
@Configuration(proxyBeanMethods = false)
public class ApiKeyCheck implements WebMvcConfigurer, HandlerInterceptor {

    private final String apiKey;

    public ApiKeyCheck(@Value("${api-key}") String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/ask", "/reindex");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (apiKey.isBlank() || !apiKey.equals(request.getHeader("X-Api-Key"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or wrong API key");
        }
        return true;
    }
}
