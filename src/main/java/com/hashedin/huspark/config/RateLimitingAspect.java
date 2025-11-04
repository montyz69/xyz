package com.hashedin.huspark.config;

import com.hashedin.huspark.exception.BadRequestException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Aspect
@Component
public class RateLimitingAspect {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingAspect.class);
    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    private static final Map<String, UserRequestTracker> requestTrackers = new ConcurrentHashMap<>();

    @Around("@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public Object checkRateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        if (username == null || username.equals("anonymousUser")) {
            return joinPoint.proceed();
        }

        UserRequestTracker tracker = requestTrackers.computeIfAbsent(username, k -> new UserRequestTracker());

        if (!tracker.allowRequest()) {
            logger.warn("Rate limit exceeded for user: {}", username);
            throw new BadRequestException("Rate limit exceeded. Please try again later.");
        }

        return joinPoint.proceed();
    }

    private static class UserRequestTracker {
        private LocalDateTime windowStart;
        private int requestCount;

        public UserRequestTracker() {
            this.windowStart = LocalDateTime.now();
            this.requestCount = 0;
        }

        public synchronized boolean allowRequest() {
            LocalDateTime now = LocalDateTime.now();

            if (now.isAfter(windowStart.plusMinutes(1))) {
                windowStart = now;
                requestCount = 0;
            }

            if (requestCount >= MAX_REQUESTS_PER_MINUTE) {
                return false;
            }

            requestCount++;
            return true;
        }
    }
}