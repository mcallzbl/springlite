package com.mcallzbl.springlite.core.io;

import java.io.IOException;
import java.io.InputStream;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
@FunctionalInterface
public interface InputStreamSource {
    /**
     * 获取资源的输入流
     *
     * @return 资源输入流
     * @throws IOException 如果无法获取输入流
     */
    InputStream getInputStream() throws IOException;
}
