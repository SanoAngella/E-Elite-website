package com.elitemedical.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Serves files saved by LocalFileStorageService back out over HTTP, so a
 * product image uploaded to elitemedical.storage.location/products/images
 * is reachable at /uploads/products/images/&lt;filename&gt;.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String storageLocation;

    public WebConfig(@Value("${elitemedical.storage.location}") String storageLocation) {
        this.storageLocation = storageLocation;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                        Object handler, Exception error) {
                if (!"POST".equals(request.getMethod()) || request.getUserPrincipal() == null) return;
                var flash = RequestContextUtils.getOutputFlashMap(request);
                String outcome = error != null || response.getStatus() >= 400 ? "error"
                        : flash != null && flash.containsKey("successMessage") ? "success" : "unconfirmed";
                org.slf4j.LoggerFactory.getLogger("admin.audit").info(
                        "event=admin_write actor={} route={} outcome={} http={}",
                        AdminLogin.actor(request.getUserPrincipal().getName()),
                        request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE),
                        outcome, response.getStatus());
            }
        }).addPathPatterns("/admin/**");
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                response.setHeader("Content-Disposition", "attachment");
                return true;
            }
        }).addPathPatterns("/uploads/products/spec-sheets/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = java.nio.file.Path.of(storageLocation).toAbsolutePath().normalize().toUri().toASCIIString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location.endsWith("/") ? location : location + "/")
                .setCacheControl(org.springframework.http.CacheControl.maxAge(java.time.Duration.ofDays(30)).cachePublic());
    }
}
