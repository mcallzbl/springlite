package com.mcallzbl.springlite.core.convert;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

/**
 * 简单的泛型类型信息提取工具
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
public class ResolvableType {

    private final Type type;
    private final Class<?> resolvedType;
    private final ResolvableType[] generics;

    private ResolvableType(Type type) {
        this.type = type;
        this.resolvedType = resolveType(type);
        this.generics = resolveGenerics(type);
    }

    public static ResolvableType forType(Type type) {
        return new ResolvableType(type);
    }

    public static ResolvableType forClass(Class<?> clazz) {
        return new ResolvableType(clazz);
    }

    public static ResolvableType forGenericInterface(Class<?> implClass, Class<?> interfaceType) {
        // 首先检查直接实现的接口
        Type[] interfaces = implClass.getGenericInterfaces();
        for (Type iface : interfaces) {
            if (iface instanceof ParameterizedType parameterizedType) {
                Type rawType = parameterizedType.getRawType();
                if (rawType instanceof Class && interfaceType.isAssignableFrom((Class<?>) rawType)) {
                    return forType(parameterizedType);
                }
            } else if (iface instanceof Class && interfaceType.isAssignableFrom((Class<?>) iface)) {
                return forType(iface);
            }
        }

        // 如果没找到，检查父类
        Class<?> superClass = implClass.getSuperclass();
        while (superClass != null && superClass != Object.class) {
            Type genericSuperclass = implClass.getGenericSuperclass();
            if (genericSuperclass instanceof ParameterizedType parameterizedType) {
                Type rawType = parameterizedType.getRawType();
                if (rawType instanceof Class && interfaceType.isAssignableFrom((Class<?>) rawType)) {
                    return forType(parameterizedType);
                }
            }
            superClass = superClass.getSuperclass();
        }

        return forClass(interfaceType);
    }

    public Class<?> getResolvedType() {
        return resolvedType;
    }

    public Class<?> toClass() {
        return resolvedType;
    }

    public ResolvableType getGeneric(int index) {
        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Type[] typeArguments = parameterizedType.getActualTypeArguments();
            if (index >= 0 && index < typeArguments.length) {
                return forType(typeArguments[index]);
            }
        }
        return null;
    }

    public ResolvableType[] getGenerics() {
        return generics;
    }

    public ResolvableType as(Class<?> targetType) {
        if (resolvedType == null || targetType == null) {
            return this;
        }

        // 如果目标类型是接口，查找该接口的泛型实现
        if (targetType.isInterface()) {
            return forGenericInterface(resolvedType, targetType);
        }

        return this;
    }

    public Class<?> resolve() {
        return resolvedType;
    }

    public ResolvableType getComponentType() {
        if (type instanceof GenericArrayType) {
            GenericArrayType arrayType = (GenericArrayType) type;
            return forType(arrayType.getGenericComponentType());
        }
        if (resolvedType != null && resolvedType.isArray()) {
            return forClass(resolvedType.getComponentType());
        }
        return null;
    }

    public boolean isArray() {
        return resolvedType != null && resolvedType.isArray();
    }

    public boolean isInterface() {
        return resolvedType != null && resolvedType.isInterface();
    }

    public boolean isAbstract() {
        return resolvedType != null &&
                (resolvedType.isInterface() ||
                        java.lang.reflect.Modifier.isAbstract(resolvedType.getModifiers()));
    }

    public String getTypeName() {
        return type != null ? type.getTypeName() :
                (resolvedType != null ? resolvedType.getName() : "null");
    }

    private ResolvableType[] resolveGenerics(Type type) {
        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Type[] typeArguments = parameterizedType.getActualTypeArguments();
            ResolvableType[] generics = new ResolvableType[typeArguments.length];
            for (int i = 0; i < typeArguments.length; i++) {
                generics[i] = forType(typeArguments[i]);
            }
            return generics;
        }
        return new ResolvableType[0];
    }

    private Class<?> resolveType(Type type) {
        if (type == null) {
            return null;
        }

        if (type instanceof Class) {
            return (Class<?>) type;
        }

        if (type instanceof ParameterizedType) {
            return resolveType(((ParameterizedType) type).getRawType());
        }

        if (type instanceof GenericArrayType) {
            Type componentType = ((GenericArrayType) type).getGenericComponentType();
            Class<?> resolvedComponent = resolveType(componentType);
            if (resolvedComponent != null) {
                return java.lang.reflect.Array.newInstance(resolvedComponent, 0).getClass();
            }
        }

        if (type instanceof TypeVariable) {
            return Object.class;
        }

        return null;
    }

    @Override
    public String toString() {
        return getTypeName();
    }
}
