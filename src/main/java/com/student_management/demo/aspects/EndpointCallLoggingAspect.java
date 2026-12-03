package com.student_management.demo.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
@Aspect
public class EndpointCallLoggingAspect {

    private final static Logger LOGGER = Logger.getLogger(EndpointCallLoggingAspect.class.getName());

    // return type, class-name.method-name(args)
    @Before("execution(* com.student_management.demo.controllers.*.*(..))") // Pointcut
    public void logIncomingRequest(JoinPoint joinPoint) // Join point
    {
        // Advice
        LOGGER.info(
                "We got an incoming request for controller : "
                        + joinPoint.getTarget().getClass().getName().replace("com.student_management.demo.controllers.", "")
                        + " For method : "
                        + joinPoint.getSignature().getName());
    }

    @AfterThrowing("execution(* com.student_management.demo.controllers.*.*(..))")
    public void logRequestErrorHappened(JoinPoint joinPoint)
    {
        LOGGER.info(
                "We have an error for controller : "
                        + joinPoint.getTarget().getClass().getName().replace("com.student_management.demo.controllers.", "")
                        + " For method : "
                        + joinPoint.getSignature().getName());
    }

    @AfterReturning("execution(* com.student_management.demo.controllers.*.*(..))")
    public void logSuccessRequestHandling(JoinPoint joinPoint)
    {
        LOGGER.info(
                "We have handled a request successfully for controller : "
                        + joinPoint.getTarget().getClass().getName().replace("com.student_management.demo.controllers.", "")
                        + " For method : "
                        + joinPoint.getSignature().getName());
    }
}
