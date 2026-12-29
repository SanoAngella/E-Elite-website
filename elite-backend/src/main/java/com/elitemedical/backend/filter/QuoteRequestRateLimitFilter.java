package com.elitemedical.backend.filter;

import com.elitemedical.backend.exception.ErrorResponse;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Deque;
import java.util.Map;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Limits how many quote requests a single client can submit in a time
 * window. POST /api/quote-requests has no authentication (it's meant to
 * be public), so without this it could be spammed with no cost to the
 * caller.
 *
 * The counters are an in-memory map keyed by IP address - simple and
 * effective for a single server instance, but it resets on restart and
 * doesn't share state across multiple instances. If this app is ever
 * scaled horizontally, replace the map with a shared store (e.g. Redis).
 */
@Component
public class QuoteRequestRateLimitFilter extends OncePerRequestFilter {

    private static final String RATE_LIMITED_METHOD = "POST";
    private static final String RATE_LIMITED_PATH = "/api/quote-requests";

    private final int maxRequests;
    private final Duration window;
    private final ObjectMapper objectMapper;
    private final Map<String, Deque<Instant>> requestTimestampsByIp;

    public QuoteRequestRateLimitFilter(
            @Value("${elitemedical.rate-limit.quote-requests.max-requests}") int maxRequests,
            @Value("${elitemedical.rate-limit.quote-requests.window-minutes}") long windowMinutes,
            ObjectMapper objectMapper) {
        this.maxRequests = maxRequests;
        this.window = Duration.ofMinutes(windowMinutes);
        this.objectMapper = objectMapper;
        this.requestTimestampsByIp = Caffeine.newBuilder().maximumSize(20000)
                .expireAfterAccess(window).<String, Deque<Instant>>build().asMap();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        if (!isRateLimitedRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = request.getRemoteAddr() + ":" + path(request);
        if (isOverLimit(clientIp)) {
            respondTooManyRequests(response, request);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String path(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    private boolean isRateLimitedRequest(HttpServletRequest request) {
        return RATE_LIMITED_METHOD.equalsIgnoreCase(request.getMethod())
                && (RATE_LIMITED_PATH.equals(path(request)) || "/api/orders".equals(path(request)));
    }

    /** Records this attempt and reports whether the caller is already at the limit. */
    private boolean isOverLimit(String clientIp) {
        Instant now = Instant.now();
        Deque<Instant> timestamps = requestTimestampsByIp.computeIfAbsent(clientIp, ip -> new ConcurrentLinkedDeque<>());

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(now.minus(window))) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                return true;
            }
            timestamps.addLast(now);
            return false;
        }
    }

    private void respondTooManyRequests(HttpServletResponse response, HttpServletRequest request) throws IOException {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.TOO_MANY_REQUESTS.value(),
                HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
                "Too many requests from this address - please try again later.",
                path(request));
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), body);
    }
}
