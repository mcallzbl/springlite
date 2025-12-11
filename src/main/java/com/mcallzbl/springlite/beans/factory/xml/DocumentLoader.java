package com.mcallzbl.springlite.beans.factory.xml;

import org.dom4j.Document;
import org.dom4j.DocumentException;

import java.io.InputStream;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/6
 * XML文档加载器接口
 * 用于将XML输入流解析为Document对象
 */
public interface DocumentLoader {

    /**
     * 从输入流加载XML文档
     *
     * @param inputStream XML输入流
     * @return 解析后的Document对象
     * @throws DocumentException 如果解析过程中发生错误
     */
    Document loadDocument(InputStream inputStream) throws DocumentException;
}