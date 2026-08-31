package com.example.lab.interceptor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色访问控制注解。标注在 Controller 方法或类上，
 * value 为允许访问的角色名（如 LAB_ADMIN / SYS_ADMIN）。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /** 允许访问的角色名列表；空数组表示任意已登录用户 */
    String[] value() default {};
}
