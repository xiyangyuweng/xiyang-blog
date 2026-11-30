package com.xiyang.my_blog.util;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import org.springframework.util.StringUtils;

import java.util.List;

// Markdown 转换工具，负责把编辑器中保存的 Markdown 转为 HTML。
public final class MarkDownUtil {

    private MarkDownUtil() {
    }

    // 使用 CommonMark 和表格扩展渲染 HTML。
    public static String mdToHtml(String markdown) {

        if (!StringUtils.hasText(markdown)) {
            return "";
        }

        List<Extension> extensions = List.of(
                TablesExtension.create()
        );

        Parser parser = Parser.builder()
                .extensions(extensions)
                .build();

        HtmlRenderer renderer = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(true)
                .build();

        Node document = parser.parse(markdown);
        return renderer.render(document);
    }
}
