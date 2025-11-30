package com.mindtrade.backend.configs;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

import static com.mindtrade.backend.user.Role.ADMIN;
import static com.mindtrade.backend.user.Role.PRODUCER;

@Configuration
public class CorsConfiguration implements Filter {

    @Value("${allowed-origin}")
    private String corsAllowedOrigin;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;
        response.setHeader("Access-Control-Allow-Origin", corsAllowedOrigin);
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setHeader("Access-Control-Expose-Headers", "authorization, otp");
        response.setHeader("Access-Control-Allow-Headers", "x-xsrf-token, x-requested-with, authorization, Content-Type, Accept, Event");
        response.setHeader("X-Frame-Options", "deny");
        response.setHeader("X-Xss-Protection", "1; mode=block");
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubdomains");
        response.setHeader("Content-Security-Policy", "default-src 'self';");
        response.setHeader("X-Permitted-Cross-Domain-Policies", "none");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Powered-By", "Mindtrade's Development Team");
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
        } else {
            chain.doFilter(req, res);
        }
    }

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void destroy() {
    }
}