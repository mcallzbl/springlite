package com.mcallzbl.springlite.util;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
public abstract class CollectionUtils {
    /**
     * Return {@code true} if the supplied Collection is {@code null} or empty.
     * Otherwise, return {@code false}.
     *
     * @param collection the Collection to check
     * @return whether the given Collection is empty
     */
    public static boolean isEmpty(@Nullable Collection<? extends @Nullable Object> collection) {
        return (collection == null || collection.isEmpty());
    }
}
