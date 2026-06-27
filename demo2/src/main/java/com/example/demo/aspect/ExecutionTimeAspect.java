package com.example.demo.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExecutionTimeAspect {

    // 1. هذه القاعدة تتنفذ على كل السيرفسات ما عدا MergedStressService
    @Around("execution(* com.example.demo.service.*.*(..)) && !target(com.example.demo.service.MergedStressService)")
    public Object measureNormalServices(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long end = System.currentTimeMillis();

        System.out.println("==================================");
        System.out.println(
                "Method: " + joinPoint.getSignature().getName() + " | Execution Time: " + (end - start) + " ms");
        System.out.println("==================================");
        return result;
    }

    // 2. هذه القاعدة مخصصة حصراً لـ MergedStressService
    @Around("execution(* com.example.demo.service.MergedStressService.*(..))")
    public Object handleStressServiceLogging(ProceedingJoinPoint joinPoint) throws Throwable {
        // لا نطبع هنا لكل طلب حتى لا نمتلئ الشاشة
        // فقط نسمح للدالة بالعمل، والطباعة ستتم مجمعة من داخل السيرفس نفسها
        return joinPoint.proceed();
    }
}