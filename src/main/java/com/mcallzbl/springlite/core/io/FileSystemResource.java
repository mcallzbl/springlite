package com.mcallzbl.springlite.core.io;

import com.mcallzbl.springlite.util.StringUtils;
import org.jspecify.annotations.Nullable;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public class FileSystemResource extends AbstractResource implements WritableResource {

    private final String path;

    private final @Nullable File file;

    private final Path filePath;

    public FileSystemResource(String path) {
        if (path == null) {
            throw new IllegalArgumentException("路径不能为空");
        }
        this.path = StringUtils.cleanPath(path);
        this.file = new File(path);
        this.filePath = this.file.toPath();
    }

    public FileSystemResource(@Nullable File file) {
        if (file == null) {
            throw new IllegalArgumentException("文件不能为空");
        }
        this.path = StringUtils.cleanPath(file.getPath());
        this.file = file;
        this.filePath = file.toPath();
    }

    @Override
    public boolean exists() {
        return (this.file != null ? this.file.exists() : Files.exists(this.filePath));
    }

    @Override
    public boolean isReadable() {
        return (this.file != null ? this.file.canRead() && !this.file.isDirectory() :
                Files.isReadable(this.filePath) && !Files.isDirectory(this.filePath));
    }

    @Override
    public InputStream getInputStream() throws IOException {
        try {
            return Files.newInputStream(this.filePath);
        } catch (NoSuchFileException ex) {
            throw new FileNotFoundException(ex.getMessage());
        }
    }

    @Override
    public boolean isWritable() {
        return (this.file != null ? this.file.canWrite() && !this.file.isDirectory() :
                Files.isWritable(this.filePath) && !Files.isDirectory(this.filePath));
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        return Files.newOutputStream(this.filePath);
    }

    @Override
    public boolean isFile() {
        return true;
    }


    @Override
    public String getDescription() {
        return "文件系统资源 [" + path + "]";
    }

    public String getPath() {
        return path;
    }

    @Override
    public File getFile() {
        return (this.file != null ? this.file : this.filePath.toFile());
    }

//    /**
//     * 获取文件的最后修改时间
//     */
//    public long lastModified() throws IOException {
//        return Files.getLastModifiedTime(file.toPath()).toMillis();
//    }
//
//    public Resource createRelative(String relativePath) {
//        if (relativePath == null) {
//            throw new IllegalArgumentException("相对路径不能为空");
//        }
//
//        try {
//            Path basePath = file.toPath();
//
//            if (Files.isRegularFile(basePath)) {
//                basePath = basePath.getParent();
//            }
//
//            Path resolvedPath = basePath.resolve(relativePath);
//            return new FileSystemResource(resolvedPath.toFile());
//        } catch (Exception ex) {
//            throw new IllegalArgumentException("无法创建相对路径资源");
//        }
//    }
}
