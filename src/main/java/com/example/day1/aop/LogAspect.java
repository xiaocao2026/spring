package com.example.day1.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.AfterReturning;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LogAspect {
    //before 表示在执行之前执行
    //JoinPoint 包含了被拦截方法的信息
    // joinPoint.getSignature().getName() 获取方法名
    @Before("execution(* com.example.day1.controller.*.*(..))")
    public void beforeMethod(JoinPoint joinPoint) {
        String methodName=joinPoint.getSignature().getName();
        System.out.println("【AOP日志】 即将执行方法:"+methodName);
    }
    @AfterReturning(pointcut="execution(* com.example.day1.controller.*.*(..))",
returning="result")//可以拿到方法的返回值
    public void afterMethod(JoinPoint joinPoint, Object result) {
        String methodName=joinPoint.getSignature().getName();
        System.out.println("【AOP日志】执行完成:"+methodName+",返回值:"+result);
    }
}
