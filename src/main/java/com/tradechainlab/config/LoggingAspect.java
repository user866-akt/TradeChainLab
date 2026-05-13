package com.tradechainlab.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    @Around("execution(* com.tradechainlab.services..*(..))")
    public Object logService(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger log = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        String method = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.debug("→ {}({})", method, args.length > 0 ? summarize(args) : "");

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long time = System.currentTimeMillis() - start;
            log.debug("← {} ({}ms)", method, time);
            return result;
        } catch (Exception e) {
            log.error("✕ {} failed: {}", method, e.getMessage());
            throw e;
        }
    }

    @Around("execution(* com.tradechainlab.controllers..*(..))")
    public Object logController(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger log = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        String method = joinPoint.getSignature().getName();

        log.info("→ {}()", method);

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long time = System.currentTimeMillis() - start;
            log.info("← {} ({}ms)", method, time);
            return result;
        } catch (Exception e) {
            log.error("✕ {} failed: {}", method, e.getMessage());
            throw e;
        }
    }

    private String summarize(Object[] args) {
        return Arrays.stream(args)
                .map(a -> {
                    if (a == null) return "null";
                    String s = a.toString();
                    return s.length() > 50 ? s.substring(0, 47) + "..." : s;
                })
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }
}