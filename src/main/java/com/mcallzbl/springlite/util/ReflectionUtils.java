package com.mcallzbl.springlite.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/11
 */
public abstract class ReflectionUtils {

    public static void makeAccessible(Constructor<?> ctor) {
        if ((!Modifier.isPublic(ctor.getModifiers()) ||
                !Modifier.isPublic(ctor.getDeclaringClass().getModifiers())) && !ctor.isAccessible()) {
            ctor.setAccessible(true);
        }
    }
}
