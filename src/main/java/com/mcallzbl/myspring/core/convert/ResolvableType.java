package com.mcallzbl.myspring.core.convert;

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

    private ResolvableType(Type type) {
        this.type = type;
        this.resolvedType = resolveType(type);
    }

    public static ResolvableType forType(Type type) {
        return new ResolvableType(type);
    }

    public static ResolvableType forClass(Class<?> clazz) {
        return new ResolvableType(clazz);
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
        if (type instanceof ParameterizedType parameterizedType) {
            Type[] typeArguments = parameterizedType.getActualTypeArguments();
            ResolvableType[] generics = new ResolvableType[typeArguments.length];
            for (int i = 0; i < typeArguments.length; i++) {
                generics[i] = forType(typeArguments[i]);
            }
            return generics;
        }
        return new ResolvableType[0];
    }

    public ResolvableType as(Class<?> targetType) {
        if (resolvedType == null || targetType == null) {
            return this;
        }

        if (targetType.isAssignableFrom(resolvedType)) {
            return forClass(targetType);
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
