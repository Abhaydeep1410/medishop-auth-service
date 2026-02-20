package com.medishop.auth.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.slf4j.MDC;

import java.util.Arrays;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    private static final String REQUEST_ID = "requestId";

    // ----------------- POINTCUTS -----------------

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerLayer() {}

    @Pointcut("within(com.medishop..service..*)")
    public void serviceLayer() {}

    @Pointcut("within(com.medishop..repository..*)")
    public void repositoryLayer() {}

    // ----------------- AROUND ADVICE -----------------

    @Around("controllerLayer() || serviceLayer() || repositoryLayer()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        String maskedArgs = Arrays.stream(joinPoint.getArgs())
                .map(this::maskIfSensitive)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(", ", "[", "]"));

        log.info("➡ {} called with {}", methodName, maskedArgs);

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable ex) {
            log.error("❌ {} threw exception: {}", methodName, ex.toString());
            throw ex;
        }

        long endTime = System.currentTimeMillis();
        log.info("⬅ {} completed in {} ms", methodName, endTime - startTime);
        return result;
    }

    // ----------------- MASKING -----------------

    private String maskIfSensitive(Object arg) {
        if (arg == null) return "";

        if (arg instanceof String s) {
            return maskString(s);
        }

        if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse) {
            return "";
        }

        return "";
    }

    private String maskString(String str) {
        if (str == null || str.length() < 3) return "***";
        return "***" + str.substring(str.length() - 3);
    }
}
