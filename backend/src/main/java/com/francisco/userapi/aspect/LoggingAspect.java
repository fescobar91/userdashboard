package com.francisco.userapi.aspect;

import java.util.Arrays;
import java.util.logging.Logger;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = Logger.getLogger(LoggingAspect.class.getName());

    private HttpServletRequest getCurrentRequest() {
        var attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    @Before("execution(* com.francisco.userapi.controller..*(..))")
    public void logBefore(JoinPoint joinPoint) {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            logger.info(() -> String.format(
                    "[%s] %s | Handler: %s | Args: %s",
                    request.getMethod(),
                    request.getRequestURI(),
                    joinPoint.getSignature().getName(),
                    Arrays.toString(joinPoint.getArgs())
            ));
        }
    }

    @AfterReturning(pointcut = "execution(* com.francisco.userapi.controller..*(..))", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            logger.info(() -> String.format(
                    "[%s] %s | Response from: %s | Returned: %s",
                    request.getMethod(),
                    request.getRequestURI(),
                    joinPoint.getSignature().getName(),
                    result != null ? result.toString() : "null"
            ));
        }
    }

    @AfterThrowing(pointcut = "execution(* com.francisco.userapi.controller..*(..))", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            logger.severe(() -> String.format(
                    "[%s] %s | Exception in: %s | Message: %s",
                    request.getMethod(),
                    request.getRequestURI(),
                    joinPoint.getSignature().getName(),
                    ex.getMessage()
            ));
        }
    }
}
