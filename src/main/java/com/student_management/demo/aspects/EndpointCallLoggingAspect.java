package com.student_management.demo.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
@Aspect
@Slf4j
public class EndpointCallLoggingAspect {
    // return type, class-name.method-name(args)
    @Before("execution(* com.student_management.demo.controllers.*.*(..))") // Pointcut
    public void logIncomingRequest(JoinPoint joinPoint) // Join point
    {
        // Advice
        log.info("We got an incoming request for controller : {} For method : {}", joinPoint.getTarget().getClass().getName().replace("com.student_management.demo.controllers.", ""), joinPoint.getSignature().getName());
    }

    @AfterThrowing("execution(* com.student_management.demo.controllers.*.*(..))")
    public void logRequestErrorHappened(JoinPoint joinPoint)
    {
        log.info("We have an error for controller : {} For method : {}", joinPoint.getTarget().getClass().getName().replace("com.student_management.demo.controllers.", ""), joinPoint.getSignature().getName());
    }

    @AfterReturning("execution(* com.student_management.demo.controllers.*.*(..))")
    public void logSuccessRequestHandling(JoinPoint joinPoint)
    {
        log.info("We have handled a request successfully for controller : {} For method : {}", joinPoint.getTarget().getClass().getName().replace("com.student_management.demo.controllers.", ""), joinPoint.getSignature().getName());
    }
}
