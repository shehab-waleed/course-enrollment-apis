package com.student_management.demo.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
@Aspect
public class RequestDurationLoggerAspect {
    private static final Logger LOGGER = Logger.getLogger(RequestDurationLoggerAspect.class.getName());


    @Around("execution(* com.student_management.demo.controllers.*.*(..))")
    public Object log(ProceedingJoinPoint pjp) throws Throwable
    {
        Long startTime = System.currentTimeMillis();

        Object result = pjp.proceed();

        Long endTime = System.currentTimeMillis();

        LOGGER.info("Time taken to execute " + pjp.getSignature().getName() + " method is " +  (endTime - startTime) + " ms");

        return result;
    }
}
