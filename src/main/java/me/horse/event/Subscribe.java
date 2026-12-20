package me.horse.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Subscribe {
    int HIGHEST = 200;
    int HIGH = 100;
    int NORMAL = 0;
    int LOW = -100;
    int LOWEST = -200;

    int priority() default NORMAL;
}
