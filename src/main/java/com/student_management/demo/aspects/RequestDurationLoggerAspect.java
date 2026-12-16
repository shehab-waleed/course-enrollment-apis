package com.student_management.demo.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
@Aspect
@Slf4j
public class RequestDurationLoggerAspect {
    @Around("@annotation(com.student_management.demo.aspects.LogRequestDuration) || @within(com.student_management.demo.aspects.LogRequestDuration)")
    public Object log(ProceedingJoinPoint pjp) throws Throwable
    {
        Long startTime = System.currentTimeMillis();

        Object result = pjp.proceed();

        Long endTime = System.currentTimeMillis();

        log.info("Time taken to execute {} method is {} ms", pjp.getSignature().getName(), endTime - startTime);

        return result;
    }
}
