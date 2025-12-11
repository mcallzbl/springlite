package com.mcallzbl.springlite.core.io;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;

/**
 * 可写资源接口
 *
 * <p>该接口扩展了Resource接口，为资源提供写入能力。
 * 实现类支持将数据写入到各种类型的资源中，包括文件、
 * 内存缓存、网络连接等。
 *
 * @author mcallzbl
 * @version 1.0
 * @see Resource 资源基础接口
 * @since 2025/12/7
 */
public interface WritableResource extends Resource {

    /**
     * 检查资源是否可写
     *
     * @return 默认返回true，表示资源可写
     */
    default boolean isWritable() {
        return true;
    }

    /**
     * 获取输出流用于写入数据
     *
     * @return 输出流对象
     * @throws IOException 如果无法获取输出流
     */
    OutputStream getOutputStream() throws IOException;

    /**
     * 获取可写字节通道
     *
     * <p>默认实现通过输出流创建可写字节通道。
     * 子类可以重写此方法提供更高效的实现。
     *
     * @return 可写字节通道
     * @throws IOException 如果无法创建字节通道
     */
    default WritableByteChannel writableChannel() throws IOException {
        return Channels.newChannel(getOutputStream());
    }

}
