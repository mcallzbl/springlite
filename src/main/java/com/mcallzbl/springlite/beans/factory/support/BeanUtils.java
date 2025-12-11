package com.mcallzbl.springlite.beans.factory.support;

import com.mcallzbl.springlite.beans.BeanInstantiationException;
import com.mcallzbl.springlite.beans.BeansException;
import com.mcallzbl.springlite.util.Assert;
import com.mcallzbl.springlite.util.ReflectionUtils;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/11
 */
public abstract class BeanUtils {
    private static final Map<Class<?>, Object> DEFAULT_TYPE_VALUES = Map.of(
            boolean.class, false,
            byte.class, (byte) 0,
            short.class, (short) 0,
            int.class, 0,
            long.class, 0L,
            float.class, 0F,
            double.class, 0D,
            char.class, '\0');

    public static <T> T instantiateClass(Constructor<T> ctor, @Nullable Object... args) throws BeansException {
        Assert.notNull(ctor, "构造器不能为空");
        try {
            ReflectionUtils.makeAccessible(ctor);
            int parameterCount = ctor.getParameterCount();
            Assert.isTrue(args.length <= parameterCount, "Can't specify more arguments than constructor parameters");
            if (parameterCount == 0) {
                return ctor.newInstance();
            }
            Class<?>[] parameterTypes = ctor.getParameterTypes();
            @Nullable Object[] argsWithDefaultValues = new Object[args.length];
            for (int i = 0; i < args.length; i++) {
                if (args[i] == null) {
                    Class<?> parameterType = parameterTypes[i];
                    argsWithDefaultValues[i] = (parameterType.isPrimitive() ? DEFAULT_TYPE_VALUES.get(parameterType) : null);
                } else {
                    argsWithDefaultValues[i] = args[i];
                }
            }
            return ctor.newInstance(argsWithDefaultValues);
        } catch (InstantiationException ex) {
            throw new BeanInstantiationException(ctor, "这是一个抽象类吗？", ex);
        } catch (IllegalAccessException ex) {
            throw new BeanInstantiationException(ctor, "构造器是否可访问？", ex);
        } catch (IllegalArgumentException ex) {
            throw new BeanInstantiationException(ctor, "构造器的参数非法", ex);
        } catch (InvocationTargetException ex) {
            throw new BeanInstantiationException(ctor, "构造器抛出异常", ex.getTargetException());
        }
    }

}
