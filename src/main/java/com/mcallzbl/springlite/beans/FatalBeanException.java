package com.mcallzbl.springlite.beans;

import org.jspecify.annotations.Nullable;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/11
 */
public class FatalBeanException extends BeansException {

    public FatalBeanException(String msg) {
        super(msg);
    }

    public FatalBeanException(String msg, @Nullable Throwable cause) {
        super(msg, cause);
    }

}
