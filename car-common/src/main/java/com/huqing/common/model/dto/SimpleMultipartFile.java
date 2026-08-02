package com.huqing.common.model.dto;

import org.springframework.web.multipart.MultipartFile;

import java.io.*;

/**
 * @Description 生产环境可用的 MultipartFile 简单实现
 * @Author huqing
 * @Date 2026/6/1 22:32
 **/
public class SimpleMultipartFile implements MultipartFile {

    private final String name;
    private final String originalFilename;
    private final String contentType;
    private final byte[] content;

    public SimpleMultipartFile(String name, String originalFilename, String contentType, InputStream inputStream) throws IOException {
        this.name = name;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        // 将流完全读入内存，避免流关闭问题
        this.content = inputStream.readAllBytes();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getOriginalFilename() {
        return originalFilename;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public boolean isEmpty() {
        return content == null || content.length == 0;
    }

    @Override
    public long getSize() {
        return content.length;
    }

    @Override
    public byte[] getBytes() throws IOException {
        return content;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return new ByteArrayInputStream(content);
    }

    @Override
    public void transferTo(File dest) throws IOException, IllegalStateException {
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            fos.write(content);
        }
    }

    // Spring 5.1+ 需要实现这个方法
    @Override
    public void transferTo(java.nio.file.Path dest) throws IOException, IllegalStateException {
        java.nio.file.Files.write(dest, content);
    }
}
