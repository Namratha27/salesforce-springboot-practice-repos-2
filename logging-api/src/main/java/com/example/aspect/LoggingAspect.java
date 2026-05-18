package com.example.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * AOP-based logging aspect.
 *
 * Demonstrates the cross-cutting concern pattern Salesforce evaluates:
 * - INFO on every public service method entry/exit
 * - DEBUG with arguments and return values
 * - ERROR on any exception thrown from service layer
 * - Execution time tracking
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Pointcut: all public methods in service package.
     */
    @Pointcut("execution(public * com.example.service.*.*(..))")
    public void serviceLayer() {}

    /**
     * Pointcut: all public methods in controller package.
     */
    @Pointcut("execution(public * com.example.controller.*.*(..))")
    public void controllerLayer() {}

    /**
     * Around advice on service layer:
     *  - INFO before call with method + args
     *  - DEBUG with return value
     *  - Execution time logging
     *  - ERROR on exception
     */
    @Around("serviceLayer()")
    public Object logServiceCall(ProceedingJoinPoint pjp) throws Throwable {
        String methodName = pjp.getSignature().toShortString();
        Object[] args = pjp.getArgs();

        log.info("[SERVICE] Entering: {} args={}", methodName, Arrays.toString(args));
        long start = System.currentTimeMillis();

        try {
            Object result = pjp.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.debug("[SERVICE] Exiting: {} returned={} in {}ms", methodName, result, elapsed);
            return result;

        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("[SERVICE] Exception in: {} after {}ms – {}: {}",
                    methodName, elapsed, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Before advice on controller layer – logs every incoming HTTP request.
     */
    @Before("controllerLayer()")
    public void logControllerEntry(JoinPoint jp) {
        log.info("[CONTROLLER] Request: {} args={}",
                jp.getSignature().toShortString(),
                Arrays.toString(jp.getArgs()));
    }

    /**
     * AfterThrowing – logs any exception that escapes the service layer.
     */
    @AfterThrowing(pointcut = "serviceLayer()", throwing = "ex")
    public void logServiceException(JoinPoint jp, Throwable ex) {
        log.error("[SERVICE] Exception thrown by: {} – {}",
                jp.getSignature().toShortString(), ex.getMessage());
    }
}
